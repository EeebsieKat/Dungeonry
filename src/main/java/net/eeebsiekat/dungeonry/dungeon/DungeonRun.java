package net.eeebsiekat.dungeonry.dungeon;

import java.util.*;

import net.eeebsiekat.dungeonry.block.entity.DungeonDoorBlockEntity;
import net.eeebsiekat.dungeonry.network.ClearPayload;
import net.eeebsiekat.dungeonry.network.MapPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.BossEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.level.Levels;

import xyz.nucleoid.fantasy.RuntimeLevelHandle;

final class DungeonRun {
    private static final int CHUNK_RADIUS = 9;
    private static final int COUNTDOWN = 100;
    private static final int MAX_STAY = 6000;

    private static final int KEEP_EMPTY = 72000; // 1 hour
    int emptyTicks;
    final Map<UUID, Vec3> lastPositions = new HashMap<>();

    private final Set<UUID> ready = new HashSet<>();
    private int stayLeft = MAX_STAY;

    final RuntimeLevelHandle handle;
    Vec3 spawn;
    final Set<UUID> members = new LinkedHashSet<>();
    final Set<UUID> downed = new HashSet<>();

    private final String name;
    private final int doorLevel;
    private final List<BlockPos> spawners = new ArrayList<>();
    private final Set<BlockPos> beaten = new HashSet<>();
    private final ServerBossEvent bar;
    private boolean cleared;
    private int countdown = COUNTDOWN;
    final GlobalPos door;

    private List<DungeonGenerator.Room> rooms;
    private final List<Identifier> floors;
    private int floor = 1;
    private List<BlockPos> hole = List.of();
    private int dropY;

    DungeonRun(RuntimeLevelHandle handle, DungeonGenerator.Layout layout, BlockPos origin, int doorLevel, String name, GlobalPos door, List<Identifier> floors) {
        this.handle = handle;
        this.spawn = layout.spawn();
        this.rooms = layout.rooms();
        this.doorLevel = doorLevel;
        this.name = name;
        this.door = door;
        this.bar = new ServerBossEvent(Mth.createInsecureUUID(level().getRandom()), Component.literal("Dungeon"),
                BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
        this.floors = floors;
        setDrop(layout.hole());
        setupSpawners(origin);
    }

    ServerLevel level() {
        return handle.asLevel();
    }

    boolean isCleared() {
        return cleared;
    }

    ServerPlayer leader() {
        for (UUID id : members) {
            for (ServerPlayer player : level().players()) {
                if (player.getUUID().equals(id)) {
                    return player;
                }
            }
        }

        return null;
    }

    private void setupSpawners(BlockPos origin) {
        ServerLevel level = level();
        int centerX = SectionPos.blockToSectionCoord(origin.getX());
        int centerZ = SectionPos.blockToSectionCoord(origin.getZ());
        int tier = tier();

        for (int x = -CHUNK_RADIUS; x <= CHUNK_RADIUS; x++) {
            for (int z = -CHUNK_RADIUS; z <= CHUNK_RADIUS; z++) {
                for (BlockEntity entity : level.getChunk(centerX + x, centerZ + z).getBlockEntities().values()) {
                    if (entity instanceof ChestBlockEntity || entity instanceof BarrelBlockEntity) {
                        RandomizableContainerBlockEntity chest = (RandomizableContainerBlockEntity) entity;
                        chest.clearContent();
                        chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, Dungeonry.id("chests/tier" + tier)));
                        chest.setLootTableSeed(level.getRandom().nextLong());
                        chest.setChanged();
                        continue;
                    }

                    if (!(entity instanceof TrialSpawnerBlockEntity spawner)) {
                        continue;
                    }

                    BlockPos pos = spawner.getBlockPos();
                    boolean sewer = rooms.stream().anyMatch(room -> room.sewer() && room.box().isInside(pos));
                    CompoundTag config = MobGroups.config(sewer, tier, level.getRandom());

                    CompoundTag tag = new CompoundTag();
                    tag.put("normal_config", config);
                    tag.put("ominous_config", config.copy());
                    tag.putInt("required_player_range", 10);
                    tag.putInt("target_cooldown_length", 1_728_000);
                    spawner.loadWithComponents(TagValueInput.create(
                            ProblemReporter.DISCARDING, level.registryAccess(), tag));
                    spawner.setChanged();
                    spawners.add(spawner.getBlockPos());
                }
            }
        }
    }

    private int baseTier() {
        return doorLevel <= 5 ? 1 : doorLevel <= 11 ? 2 : 3;
    }

    private int tier() {
        return Math.min(3, baseTier() + (floor - 1) / 2);
    }

    boolean tick(MinecraftServer server) {
        emptyTicks = 0;

        if (isDelve() && level().players().stream().anyMatch(player -> player.getY() < dropY - 3)) {
            descend(server);
        }

        if (server.getTickCount() % 5 == 0) {
            sendMap();
        }

        if (spawners.isEmpty()) {
            return false;
        }

        if (cleared) {
            stayLeft--;
            countdown = allReady() ? countdown - 1 : COUNTDOWN;
        }

        if (server.getTickCount() % 10 == 0) {
            update(server);
        }

        return cleared && (countdown <= 0 || stayLeft <= 0);
    }

    void toggleReady(ServerPlayer player) {
        if (!ready.remove(player.getUUID())) {
            ready.add(player.getUUID());
        }
    }

    private int readyCount() {
        return (int) level().players().stream().filter(player -> ready.contains(player.getUUID())).count();
    }

    private boolean allReady() {
        return !level().players().isEmpty() && readyCount() == level().players().size();
    }

    private void sendMap() {
        List<MapPayload.Room> shown = rooms.stream()
                .map(room -> new MapPayload.Room(room.box().minX(), room.box().minZ(),
                        room.box().getXSpan(), room.box().getZSpan(),
                        spawners.stream().anyMatch(pos -> !beaten.contains(pos) && room.box().isInside(pos))))
                .toList();
        List<MapPayload.Dot> dots = level().players().stream()
                .map(player -> new MapPayload.Dot(player.getUUID(), player.getBlockX(), player.getBlockZ()))
                .toList();
        ServerPlayer leader = leader();

        for (ServerPlayer player : level().players()) {
            String button = !cleared ? "Leave Dungeon"
                    : (ready.contains(player.getUUID()) ? "Not Ready" : "Ready to Leave")
                    + " (" + readyCount() + "/" + level().players().size() + ")";
            ServerPlayNetworking.send(player, new MapPayload(shown, dots, cleared || player == leader, button));
        }
    }

    private void update(MinecraftServer server) {
        for (ServerPlayer player : List.copyOf(bar.getPlayers())) {
            if (player.hasDisconnected() || player.level() != level()) {
                bar.removePlayer(player);
            }
        }

        level().players().forEach(bar::addPlayer);

        if (cleared) {
            int seconds = stayLeft / 20;
            String text = allReady()
                    ? "Leaving in " + (countdown / 20 + 1)
                    : String.format("Cleared! Ready: %d/%d (Esc) - closes in %d:%02d",
                    readyCount(), level().players().size(), seconds / 60, seconds % 60);
            bar.setName(Component.literal(text));
            bar.setColor(BossEvent.BossBarColor.GREEN);
            bar.setProgress(Math.max(0, stayLeft) / (float) MAX_STAY);
            return;
        }

        for (BlockPos pos : spawners) {
            if (isBeaten(level().getBlockState(pos))) {
                beaten.add(pos);
            }
        }

        if (isDelve()) {
            int needed = (spawners.size() + 1) / 2 - beaten.size();

            if (needed <= 0) {
                openDrop();
            }

            bar.setName(Component.literal("Floor " + floor + (needed > 0
                    ? " - Spawners to open the drop: " + needed : " - The drop is open!")));
            bar.setProgress(Math.min(1.0F, beaten.size() / (float) ((spawners.size() + 1) / 2)));
            return;
        }

        int left = spawners.size() - beaten.size();
        bar.setName(Component.literal("Spawners left: " + left));
        bar.setProgress(left / (float) spawners.size());

        if (left == 0) {
            clear(server);
        }
    }

    private static boolean isBeaten(BlockState state) {
        if (!state.hasProperty(TrialSpawnerBlock.STATE)) {
            return true;
        }

        TrialSpawnerState spawner = state.getValue(TrialSpawnerBlock.STATE);
        return spawner == TrialSpawnerState.WAITING_FOR_REWARD_EJECTION || spawner == TrialSpawnerState.EJECTING_REWARD || spawner == TrialSpawnerState.COOLDOWN;
    }

    void clear(MinecraftServer server) {
        if (isDelve()) {
            openDrop();
            return;
        }

        if (cleared) {
            return;
        }

        cleared = true;

        for (UUID id : members) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);

            if (player == null || downed.contains(id) || player.level() != level()) {
                continue;
            }

            reward(player, fullXp());
            List<ItemStack> loot = new ArrayList<>();

            if (tier() == 3) {
                giveExotic(server, player, loot);
            }

            giveLoot(server, player, tier(), 1.0F, loot);

            Dungeons.showResult(player, new ClearPayload(name, doorLevel, Levels.get(player),
                    Levels.getXp(player), fullXp(), false, loot));
        }

        update(server);
    }

    private static void reward(ServerPlayer player, int xp) {
        int gained = Levels.addXp(player, xp);
        player.sendSystemMessage(Component.literal("Dungeon reward: +" + xp + " XP"));

        if (gained > 0) {
            player.sendSystemMessage(Component.literal(
                    "You earned the " + Levels.cardName(Levels.get(player)) + " card"));
        }
    }

    private void give(ServerPlayer player, ItemStack stack, List<ItemStack> shown) {
        merge(shown, stack);

        if (!player.getInventory().add(stack)) {
            player.spawnAtLocation((ServerLevel) player.level(), stack);
        }
    }

    void close() {
        bar.removeAllPlayers();

        if (!cleared) {
            String message = wiped() ? "The party was wiped out. The dungeon has closed"
                    : "Your unfinished dungeon has closed";

            for (UUID id : members) {
                ServerPlayer player = level().getServer().getPlayerList().getPlayer(id);

                if (player != null) {
                    player.sendSystemMessage(Component.literal(message));
                }
            }
        }

        ServerLevel doorLevelWorld = level().getServer().getLevel(door.dimension());

        if (doorLevelWorld != null
                && doorLevelWorld.getBlockEntity(door.pos()) instanceof DungeonDoorBlockEntity entity) {
            long minutes = 4L * baseTier() * (cleared || floor > 1 ? 1 : 2);
            entity.lock(minutes * 60 * 20);
        }

        handle.delete();
    }

    private static void merge(List<ItemStack> list, ItemStack stack) {
        for (ItemStack existing : list) {
            if (ItemStack.isSameItemSameComponents(existing, stack)) {
                existing.grow(stack.getCount());
                return;
            }
        }

        list.add(stack.copy());
    }

    boolean wiped() {
        return !members.isEmpty() && downed.containsAll(members);
    }

    boolean waitEmpty() {
        bar.removeAllPlayers();
        emptyTicks++;
        return cleared || wiped() || emptyTicks >= KEEP_EMPTY;
    }

    void payDowned(MinecraftServer server, ServerPlayer player) {
        if (cleared || spawners.isEmpty()) {
            return;
        }

        List<ItemStack> loot = new ArrayList<>();
        String title = name;
        int xp = 0;

        if (isDelve()) {
            title = name + " - Floor " + floor;

            for (int done = 1; done < floor; done++) {
                xp += 40 + 10 * (done - 1) + 5 * (doorLevel - 1);
                giveLoot(server, player, Math.min(3, baseTier() + (done - 1) / 2), 1.0F, loot);

                if (done % 5 == 0) {
                    giveExotic(server, player, loot);
                }
            }
        } else {
            float share = beaten.size() / (float) spawners.size();
            xp = Math.round(fullXp() * share);
            giveLoot(server, player, tier(), share, loot);
        }

        reward(player, xp);
        Dungeons.showResult(player, new ClearPayload(title, doorLevel, Levels.get(player),
                Levels.getXp(player), xp, true, loot));
    }

    private void giveExotic(MinecraftServer server, ServerPlayer player, List<ItemStack> shown) {
        ItemStack exotic = ExoticWeapons.roll(server, level().getRandom());

        if (!exotic.isEmpty()) {
            give(player, exotic, shown);
        }
    }

    private void giveLoot(MinecraftServer server, ServerPlayer player, int tier, float share, List<ItemStack> shown) {
        LootTable table = server.reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, Dungeonry.id("dungeon/tier" + tier)));
        LootParams params = new LootParams.Builder(level())
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.GIFT);

        List<ItemStack> rolled = new ArrayList<>(table.getRandomItems(params));
        Collections.shuffle(rolled);

        for (ItemStack stack : rolled.subList(0, Math.round(rolled.size() * share))) {
            give(player, stack, shown);
        }
    }

    private int fullXp() {
        return 50 + 25 * (doorLevel - 1);
    }

    private boolean isDelve() {
        return !floors.isEmpty();
    }

    private void setDrop(List<BlockPos> bars) {
        hole = bars;
        dropY = bars.isEmpty() ? 0 : bars.getFirst().getY();
    }

    private void openDrop() {
        if (hole.isEmpty()) {
            return;
        }

        hole.forEach(pos -> level().setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL));
        hole = List.of();
        level().players().forEach(player -> player.sendSystemMessage(Component.literal("The drop has opened")));
    }

    private void descend(MinecraftServer server) {
        Identifier id = floors.get(floor % floors.size());
        var pool = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL)
                .get(ResourceKey.create(Registries.TEMPLATE_POOL, id));
        DungeonGenerator.Layout layout = null;
        BlockPos origin = null;

        for (int attempt = 0; attempt < 20 && layout == null && pool.isPresent(); attempt++) {
            origin = new BlockPos(floor * 512, 64, attempt * 512);
            layout = DungeonGenerator.generate(level(), pool.get(), origin, id, DungeonGenerator.FLOOR, true);
        }

        if (layout != null) {
            floor++;
            spawners.clear();
            beaten.clear();
            lastPositions.clear();
            spawn = layout.spawn();
            rooms = layout.rooms();
            setDrop(layout.hole());
            setupSpawners(origin);
        } else {
            System.out.println("[Dungeonry] Couldn't build floor " + id);
        }

        for (ServerPlayer player : List.copyOf(level().players())) {
            Dungeons.teleport(player, level(), spawn, player.getYRot());
            player.resetFallDistance();
        }
    }
}