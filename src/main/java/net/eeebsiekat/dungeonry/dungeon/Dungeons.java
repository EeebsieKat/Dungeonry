package net.eeebsiekat.dungeonry.dungeon;

import static net.minecraft.commands.Commands.literal;
import static net.minecraft.commands.Commands.argument;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.level.Levels;
import net.eeebsiekat.dungeonry.block.ModBlocks;
import net.eeebsiekat.dungeonry.block.custom.DungeonDoorBlock;
import net.eeebsiekat.dungeonry.block.entity.DungeonDoorBlockEntity;
import net.eeebsiekat.dungeonry.network.ClearPayload;
import net.eeebsiekat.dungeonry.network.LeaveDungeonPayload;
import net.eeebsiekat.dungeonry.network.MapPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import xyz.nucleoid.fantasy.Fantasy;
import xyz.nucleoid.fantasy.RuntimeLevelConfig;
import xyz.nucleoid.fantasy.RuntimeLevelHandle;
import xyz.nucleoid.fantasy.util.VoidChunkGenerator;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

public final class Dungeons {
    private static final int MAX_ACTIVE = 3;
    private static final int MAX_ATTEMPTS = 20;
    private static final int MAX_KEPT = 10;
    private static final BlockPos ORIGIN = new BlockPos(0, 64, 0);
    private static final Set<ServerPlayer> DOWNED = new HashSet<>();

    private record ReturnPoint(ResourceKey<Level> dimension, Vec3 pos, float yaw, float pitch, GameType mode) {
        static final Codec<ReturnPoint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(ReturnPoint::dimension),
                Vec3.CODEC.fieldOf("pos").forGetter(ReturnPoint::pos),
                Codec.FLOAT.fieldOf("yaw").forGetter(ReturnPoint::yaw),
                Codec.FLOAT.fieldOf("pitch").forGetter(ReturnPoint::pitch),
                GameType.CODEC.optionalFieldOf("mode", GameType.SURVIVAL).forGetter(ReturnPoint::mode)
        ).apply(instance, ReturnPoint::new));
    }

    private static final AttachmentType<ReturnPoint> RETURN = AttachmentRegistry.<ReturnPoint>create(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "dungeon_return"),
            builder -> builder.persistent(ReturnPoint.CODEC));

    private static final List<DungeonRun> RUNS = new ArrayList<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(Dungeons::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> RUNS.clear());
        ServerLivingEntityEvents.ALLOW_DEATH.register(Dungeons::allowDeath);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (handler.player.hasAttached(RETURN)) {
                DungeonRun run = find((ServerLevel) handler.player.level());

                if (run == null || run.downed.contains(handler.player.getUUID())) {
                    sendBack(handler.player);
                } else if (handler.player.position().distanceTo(run.spawn) > 256) {
                    teleport(handler.player, run.level(), run.spawn, 0);
                }
            }
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                dispatcher.register(literal("dungeon")
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .then(literal("leave").executes(Dungeons::leave))
                        .then(literal("clear").executes(Dungeons::clear))
                        .then(literal("reload").executes(context -> DungeonTypes.load() & ExoticWeapons.load() ? 1 : 0))
                        .then(literal("place").then(argument("pos", BlockPosArgument.blockPos())
                                .then(argument("type", StringArgument.word())
                                        .then(argument("level", StringArgument.word()).executes(Dungeons::place)))))));

        ServerPlayNetworking.registerGlobalReceiver(LeaveDungeonPayload.TYPE,
                (payload, context) -> leaveParty(context.player()));
    }

    public static boolean isDoorBusy(GlobalPos door) {
        return RUNS.stream().anyMatch(run -> run.door.equals(door));
    }

    private static void leaveParty(ServerPlayer player) {
        DungeonRun run = find((ServerLevel) player.level());

        if (run == null) {
            return;
        }

        if (run.isCleared()) {
            run.toggleReady(player);
            return;
        }

        if (run.leader() != player) {
            return;
        }

        for (ServerPlayer member : List.copyOf(run.level().players())) {
            if (isInside(member)) {
                sendBack(member);
            }
        }
    }

    private static int leave(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();

        if (!player.hasAttached(RETURN)) {
            return fail(context, "You're not in a dungeon");
        }

        sendBack(player);
        return 1;
    }

    private static void sendBack(ServerPlayer player) {
        ReturnPoint point = player.getAttached(RETURN);
        MinecraftServer server = player.level().getServer();
        ServerLevel target = server.getLevel(point.dimension());

        if (target == null) {
            target = server.overworld();
        }

        DungeonRun run = find((ServerLevel) player.level());

        if (run != null) {
            run.lastPositions.put(player.getUUID(), player.position());
        }

        player.removeAttached(RETURN);
        player.teleport(new TeleportTransition(target, point.pos(), Vec3.ZERO,
                point.yaw(), point.pitch(), TeleportTransition.DO_NOTHING));
        player.setGameMode(point.mode());
        ServerPlayNetworking.send(player, MapPayload.EMPTY);
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayer player : DOWNED) {
            if (!player.hasDisconnected() && player.hasAttached(RETURN)) {
                DungeonRun run = find((ServerLevel) player.level());
                sendBack(player);
                player.resetFallDistance();
                player.sendSystemMessage(Component.literal("You went down and were pulled out"));

                if (run != null) {
                    run.payDowned(server, player);
                }
            }
        }

        DOWNED.clear();

        RUNS.removeIf(run -> {
            if (run.level().players().isEmpty()) {
                if (!run.waitEmpty()) {
                    return false;
                }

                run.close();
                return true;
            }

            if (run.tick(server)) {
                for (ServerPlayer player : List.copyOf(run.level().players())) {
                    if (isInside(player)) {
                        sendBack(player);
                    }
                }
            }

            return false;
        });
    }

    private static int fail(CommandContext<CommandSourceStack> context, String message) {
        context.getSource().sendFailure(Component.literal(message));
        return 0;
    }

    static void showResult(ServerPlayer player, ClearPayload result) {
        ServerPlayNetworking.send(player, result);
    }

    public static boolean isActive(RuntimeLevelHandle handle) {
        return RUNS.stream().anyMatch(run -> run.handle == handle);
    }

    public static RuntimeLevelHandle create(MinecraftServer server, DungeonTypes.Type type, int doorLevel, GlobalPos door) {
        Identifier id = Identifier.parse(type.structure());
        Optional<Holder.Reference<StructureTemplatePool>> pool = server.registryAccess()
                .lookupOrThrow(Registries.TEMPLATE_POOL)
                .get(ResourceKey.create(Registries.TEMPLATE_POOL, id));
        Optional<StructureTemplate> template = server.getStructureTemplateManager().get(id);

        long occupied = RUNS.stream().filter(run -> !run.level().players().isEmpty()).count();

        if (occupied >= MAX_ACTIVE || pool.isEmpty() && template.isEmpty()) {
            return null;
        }

        if (RUNS.size() >= MAX_KEPT) {
            RUNS.stream()
                    .filter(run -> run.level().players().isEmpty())
                    .max(Comparator.comparingInt(run -> run.emptyTicks))
                    .ifPresent(run -> {
                        run.close();
                        RUNS.remove(run);
                    });
        }

        List<Identifier> floors = type.floors() == null ? List.of()
                : type.floors().stream().map(Identifier::parse).toList();
        DungeonGenerator.Size size = floors.isEmpty() ? DungeonGenerator.size(doorLevel <= 5 ? 0
                : doorLevel <= 11 ? 1 : 2) : DungeonGenerator.FLOOR;

        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            RuntimeLevelHandle run = Fantasy.get(server).openTemporaryLevel(new RuntimeLevelConfig()
                    .setSeed(ThreadLocalRandom.current().nextLong())
                    .setGenerator(new VoidChunkGenerator(server))
                    .setGameRule(GameRules.MOB_GRIEFING, false)
                    .setDifficulty(Difficulty.NORMAL)
                    .setGameRule(GameRules.KEEP_INVENTORY, true));

            DungeonGenerator.Layout layout = pool.isPresent() ? DungeonGenerator.generate(run.asLevel(), pool.get(), ORIGIN, id, size, !floors.isEmpty())
                    : placeRoom(run.asLevel(), template.get());

            if (layout != null) {
                RUNS.add(new DungeonRun(run, layout, ORIGIN, doorLevel, type.name(), door, floors));
                return run;
            }

            run.delete();
        }

        System.out.println("[Dungeonry] No valid layout for " + id + " after " + MAX_ATTEMPTS + " tries");
        return null;
    }

    private static DungeonGenerator.Layout placeRoom(ServerLevel level, StructureTemplate template) {
        template.placeInWorld(level, ORIGIN, ORIGIN, new StructurePlaceSettings(),
                level.getRandom(), Block.UPDATE_CLIENTS);
        Vec3 spawn = new Vec3(ORIGIN.getX() + template.getSize().getX() / 2.0, ORIGIN.getY() + 1,
                ORIGIN.getZ() + template.getSize().getZ() / 2.0);
        return new DungeonGenerator.Layout(spawn, List.of(new DungeonGenerator.Room(
                template.getBoundingBox(new StructurePlaceSettings(), ORIGIN), false)), List.of());
    }

    public static void send(ServerPlayer player, RuntimeLevelHandle run, Vec3 returnPos, float returnYaw) {
        heal(player);
        player.setAttached(RETURN, new ReturnPoint(player.level().dimension(), returnPos, returnYaw, 0,
                player.gameMode.getGameModeForPlayer()));
        DungeonRun active = find(run.asLevel());
        active.members.add(player.getUUID());
        teleport(player, run.asLevel(), active.spawn, 0);
        player.setGameMode(GameType.ADVENTURE);
    }

    public static void teleport(ServerPlayer player, ServerLevel level, Vec3 pos, float yaw) {
        player.teleport(new TeleportTransition(level, pos, Vec3.ZERO, yaw, 0, TeleportTransition.DO_NOTHING));
    }

    private static int place(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getBlockPos(context, "pos");
        String type = StringArgument.getString(context, "type");
        String number = StringArgument.getString(context, "level");

        if (DungeonTypes.byId(type) == null) {
            return fail(context, "No dungeon type called " + type);
        }

        if (!number.matches("[0-9]{1,2}") || Integer.parseInt(number) < Levels.MIN
                || Integer.parseInt(number) > Levels.MAX) {
            return fail(context, "Level must be " + Levels.MIN + " to " + Levels.MAX);
        }

        Direction facing = Direction.fromYRot(context.getSource().getRotation().y).getOpposite();
        ServerLevel level = context.getSource().getLevel();

        for (int col = 0; col <= 4; col++) {
            for (int row = 0; row <= 3; row++) {
                level.setBlock(DungeonDoorBlock.part(pos, facing, col, row), ModBlocks.DUNGEON_DOOR.defaultBlockState()
                        .setValue(DungeonDoorBlock.FACING, facing)
                        .setValue(DungeonDoorBlock.COL, col)
                        .setValue(DungeonDoorBlock.ROW, row), Block.UPDATE_ALL);
            }
        }

        if (level.getBlockEntity(pos) instanceof DungeonDoorBlockEntity door) {
            door.setup(type, Integer.parseInt(number));
        }

        return 1;
    }

    public static boolean isInside(ServerPlayer player) {
        return player.hasAttached(RETURN);
    }

    private static boolean allowDeath(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof ServerPlayer player && isInside(player)) {
            player.setHealth(player.getMaxHealth());
            player.clearFire();
            DOWNED.add(player);
            DungeonRun run = find((ServerLevel) player.level());

            if (run != null) {
                run.downed.add(player.getUUID());
            }
            return false;
        }

        return true;
    }

    private static void heal(ServerPlayer player) {
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(5.0F);
        player.clearFire();
        player.setAirSupply(player.getMaxAirSupply());
        player.resetFallDistance();

        for (MobEffectInstance effect : List.copyOf(player.getActiveEffects())) {
            if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                player.removeEffect(effect.getEffect());
            }
        }
    }

    private static int clear(CommandContext<CommandSourceStack> context) {
        DungeonRun run = find(context.getSource().getLevel());

        if (run == null) {
            return fail(context, "You're not in a dungeon");
        }

        run.clear(context.getSource().getServer());
        return 1;
    }

    private static DungeonRun find(ServerLevel level) {
        return RUNS.stream().filter(run -> run.level() == level).findFirst().orElse(null);
    }

    private static DungeonRun findByDoor(GlobalPos door) {
        return RUNS.stream().filter(run -> run.door.equals(door)).findFirst().orElse(null);
    }

    public static boolean canReturn(ServerPlayer player, GlobalPos door) {
        DungeonRun run = findByDoor(door);
        return run != null && run.members.contains(player.getUUID()) && !run.downed.contains(player.getUUID());
    }

    public static void rejoin(ServerPlayer player, GlobalPos door, Vec3 returnPos, float returnYaw) {
        DungeonRun run = findByDoor(door);
        player.setAttached(RETURN, new ReturnPoint(player.level().dimension(), returnPos, returnYaw, 0,
                player.gameMode.getGameModeForPlayer()));
        teleport(player, run.level(), run.lastPositions.getOrDefault(player.getUUID(), run.spawn), player.getYRot());
        player.setGameMode(GameType.ADVENTURE);
    }

    public static boolean abandon(GlobalPos door) {
        DungeonRun run = findByDoor(door);

        if (run == null || !run.level().players().isEmpty()) {
            return false;
        }

        run.close();
        RUNS.remove(run);
        return true;
    }
}