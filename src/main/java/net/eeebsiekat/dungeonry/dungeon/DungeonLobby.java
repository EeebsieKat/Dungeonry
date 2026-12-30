package net.eeebsiekat.dungeonry.dungeon;

import java.util.*;

import net.eeebsiekat.dungeonry.level.Levels;
import net.eeebsiekat.dungeonry.network.LobbyActionPayload;
import net.eeebsiekat.dungeonry.network.LobbyPayload;
import net.eeebsiekat.dungeonry.party.Party;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import xyz.nucleoid.fantasy.RuntimeLevelHandle;

public final class DungeonLobby {
    private static final EquipmentSlot[] SHOWN = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };

    private static final class Lobby {
        final String dungeon;
        final int level;
        final UUID party;
        final Set<UUID> waiting = new LinkedHashSet<>();

        Lobby(String dungeon, int level, UUID party) {
            this.dungeon = dungeon;
            this.level = level;
            this.party = party;
        }
    }

    private static final Map<GlobalPos, Lobby> LOBBIES = new HashMap<>();

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(LobbyActionPayload.TYPE,
                (payload, context) -> action(context.player(), payload.start()));
        ServerTickEvents.END_SERVER_TICK.register(DungeonLobby::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> LOBBIES.clear());
    }

    public static String join(ServerPlayer player, GlobalPos door, String dungeon, int level) {
        MinecraftServer server = player.level().getServer();

        if (find(player) != null) {
            return null;
        }

        if (Levels.get(player) < level) {
            return "You need a " + Levels.cardName(level) + " card";
        }

        Lobby lobby = LOBBIES.get(door);

        if (lobby == null) {
            lobby = new Lobby(dungeon, level, Party.id(player));
        } else if (Party.id(player) != null && !Party.id(player).equals(lobby.party)) {
            return "Your party needs its own door";
        }

        Set<ServerPlayer> group = group(server, lobby);

        if (!group.contains(player) && group.size() >= Party.MAX_SIZE) {
            return "That group is full";
        }

        lobby.waiting.add(player.getUUID());
        LOBBIES.put(door, lobby);
        refresh(server, lobby);
        return null;
    }

    private static GlobalPos find(ServerPlayer player) {
        for (Map.Entry<GlobalPos, Lobby> entry : LOBBIES.entrySet()) {
            if (entry.getValue().waiting.contains(player.getUUID())) {
                return entry.getKey();
            }
        }

        return null;
    }

    private static Set<ServerPlayer> group(MinecraftServer server, Lobby lobby) {
        Set<ServerPlayer> group = new LinkedHashSet<>();

        if (lobby.party != null) {
            group.addAll(Party.members(server, lobby.party));
        }

        for (UUID id : lobby.waiting) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);

            if (player != null) {
                group.add(player);
            }
        }

        return group;
    }

    private static ServerPlayer starter(MinecraftServer server, Lobby lobby) {
        if (lobby.party != null) {
            List<ServerPlayer> members = Party.members(server, lobby.party);

            if (!members.isEmpty()) {
                return members.getFirst();
            }
        }

        return group(server, lobby).stream().findFirst().orElse(null);
    }

    private static String problem(ServerPlayer player, int level) {
        if (!player.isAlive()) {
            return "Down";
        }

        if (Dungeons.isInside(player)) {
            return "In a dungeon";
        }

        return Levels.get(player) < level ? "Level too low" : "";
    }

    private static void refresh(MinecraftServer server, Lobby lobby) {
        DungeonTypes.Type type = DungeonTypes.byId(lobby.dungeon);
        ServerPlayer starter = starter(server, lobby);
        List<LobbyPayload.Member> members = new ArrayList<>();
        boolean ready = true;

        for (ServerPlayer player : group(server, lobby)) {
            List<ItemStack> equipment = new ArrayList<>();

            for (EquipmentSlot slot : SHOWN) {
                equipment.add(player.getItemBySlot(slot).copy());
            }

            String problem = problem(player, lobby.level);
            ready &= problem.isEmpty();
            members.add(new LobbyPayload.Member(player.getUUID(), player.getScoreboardName(),
                    Levels.get(player), lobby.waiting.contains(player.getUUID()), problem, equipment));
        }

        for (UUID id : lobby.waiting) {
            ServerPlayer viewer = server.getPlayerList().getPlayer(id);

            if (viewer != null) {
                ServerPlayNetworking.send(viewer, new LobbyPayload(
                        type == null ? lobby.dungeon : type.name(), lobby.level,
                        starter == null ? "" : starter.getScoreboardName(),
                        ready && viewer == starter, members));
            }
        }
    }

    private static void close(ServerPlayer player) {
        ServerPlayNetworking.send(player, new LobbyPayload("", 0, "", false, List.of()));
    }

    private static void action(ServerPlayer player, boolean start) {
        GlobalPos door = find(player);

        if (door == null) {
            return;
        }

        MinecraftServer server = player.level().getServer();
        Lobby lobby = LOBBIES.get(door);

        if (!start) {
            lobby.waiting.remove(player.getUUID());
            close(player);

            if (lobby.waiting.isEmpty()) {
                LOBBIES.remove(door);
            } else {
                refresh(server, lobby);
            }

            return;
        }

        Set<ServerPlayer> group = group(server, lobby);
        DungeonTypes.Type type = DungeonTypes.byId(lobby.dungeon);

        if (player != starter(server, lobby) || type == null || group.size() > Party.MAX_SIZE
                || group.stream().anyMatch(member -> !problem(member, lobby.level).isEmpty())) {
            player.sendOverlayMessage(Component.literal("The group isn't ready"));
            return;
        }

        if (Dungeons.isDoorBusy(door)) {
            player.sendOverlayMessage(Component.literal("A group is already inside"));
            return;
        }

        RuntimeLevelHandle run = Dungeons.create(server, type, lobby.level, door);

        if (run == null) {
            player.sendOverlayMessage(Component.literal("All dungeons are busy. Try again soon"));
            return;
        }

        LOBBIES.remove(door);

        for (ServerPlayer member : group) {
            close(member);
            member.stopRiding();

            if (member.isSleeping()) {
                member.stopSleeping();
            }

            Vec3 from = member.position();
            Dungeons.send(member, run, from, member.getYRot());
        }
    }

    private static void tick(MinecraftServer server) {
        if (server.getTickCount() % 10 != 0) {
            return;
        }

        LOBBIES.entrySet().removeIf(entry -> {
            GlobalPos door = entry.getKey();
            Lobby lobby = entry.getValue();

            lobby.waiting.removeIf(id -> {
                ServerPlayer player = server.getPlayerList().getPlayer(id);

                if (player == null) {
                    return true;
                }

                boolean gone = !player.isAlive() || !player.level().dimension().equals(door.dimension())
                        || player.blockPosition().distSqr(door.pos()) > 64; // Walked 8 blocks off

                if (gone) {
                    close(player);
                }

                return gone;
            });

            if (lobby.waiting.isEmpty()) {
                return true;
            }

            refresh(server, lobby);
            return false;
        });
    }
}