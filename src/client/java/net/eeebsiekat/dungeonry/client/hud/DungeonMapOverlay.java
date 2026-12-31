package net.eeebsiekat.dungeonry.client.hud;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

import net.eeebsiekat.dungeonry.network.MapPayload;

public final class DungeonMapOverlay {
    private static final int RADIUS = 64;
    private static final double SCALE = 0.125;
    private static final double HEIGHT = 0.4;
    private static final double FADE_START = 16;
    private static final double FADE_END = 40;
    private static final int PIECE = 4;

    private record Strip(int x1, int z1, int x2, int z2, boolean pending) {}

    private record Edge(int x1, int z1, int x2, int z2) {}

    public static boolean enabled;
    private static List<Strip> strips = List.of();
    private static List<Edge> edges = List.of();

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(DungeonMapOverlay::tick);
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> draw());
    }

    private static void tick(Minecraft client) {
        if (!enabled || client.player == null || DungeonMapHud.map.rooms().isEmpty()) {
            strips = List.of();
            edges = List.of();
        } else if (client.player.tickCount % 10 == 0 || strips.isEmpty()) {
            build(scan(client.level, client.player.blockPosition()));
        }
    }

    private static Set<BlockPos> scan(Level level, BlockPos feet) {
        Set<BlockPos> visited = new HashSet<>();
        Set<BlockPos> flat = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        for (int down = 0; down <= 6; down++) {
            BlockPos start = feet.below(down);

            if (isFloor(level, start)) {
                visited.add(start);
                queue.add(start);
                break;
            }
        }

        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            flat.add(new BlockPos(pos.getX(), 0, pos.getZ()));

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(direction);

                if (Math.abs(next.getX() - feet.getX()) > RADIUS
                        || Math.abs(next.getZ() - feet.getZ()) > RADIUS) {
                    continue;
                }

                for (int dy = 1; dy >= -3; dy--) {
                    BlockPos step = next.above(dy);

                    if (isFloor(level, step)) {
                        if (visited.add(step)) {
                            queue.add(step);
                        }
                        break;
                    }
                }
            }
        }

        return flat;
    }

    private static boolean isFloor(Level level, BlockPos pos) {
        return !isEmpty(level, pos) && isEmpty(level, pos.above()) && isEmpty(level, pos.above(2));
    }

    private static boolean isEmpty(Level level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    private static void build(Set<BlockPos> flat) {
        Map<BlockPos, Boolean> pending = new HashMap<>();
        List<Strip> newStrips = new ArrayList<>();
        List<Edge> newEdges = new ArrayList<>();

        for (BlockPos cell : flat) {
            pending.put(cell, isPending(cell));
        }

        for (BlockPos cell : flat) {
            boolean red = pending.get(cell);

            if (Math.floorMod(cell.getX(), PIECE) == 0 || pending.get(cell.west()) != Boolean.valueOf(red)) {
                int length = 1;

                while (Math.floorMod(cell.getX() + length, PIECE) != 0
                        && pending.get(cell.east(length)) == Boolean.valueOf(red)) {
                    length++;
                }

                newStrips.add(new Strip(cell.getX(), cell.getZ(), cell.getX() + length, cell.getZ() + 1, red));
            }

            for (Direction side : Direction.Plane.HORIZONTAL) {
                Direction along = side.getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
                int position = along == Direction.EAST ? cell.getX() : cell.getZ();

                if (!isEdge(flat, cell, side) || Math.floorMod(position, PIECE) != 0
                        && isEdge(flat, cell.relative(along.getOpposite()), side)) {
                    continue;
                }

                int length = 1;

                while (Math.floorMod(position + length, PIECE) != 0
                        && isEdge(flat, cell.relative(along, length), side)) {
                    length++;
                }

                int x = cell.getX() + (side == Direction.EAST ? 1 : 0);
                int z = cell.getZ() + (side == Direction.SOUTH ? 1 : 0);
                newEdges.add(new Edge(x, z, x + along.getStepX() * length, z + along.getStepZ() * length));
            }
        }

        strips = newStrips;
        edges = newEdges;
    }

    private static boolean isEdge(Set<BlockPos> flat, BlockPos cell, Direction side) {
        return flat.contains(cell) && !flat.contains(cell.relative(side));
    }

    private static boolean isPending(BlockPos cell) {
        for (MapPayload.Room room : DungeonMapHud.map.rooms()) {
            if (room.pending() && cell.getX() >= room.x() && cell.getX() < room.x() + room.width()
                    && cell.getZ() >= room.z() && cell.getZ() < room.z() + room.depth()) {
                return true;
            }
        }

        return false;
    }

    private static void draw() {
        Minecraft client = Minecraft.getInstance();

        if (strips.isEmpty() || client.player == null) {
            return;
        }

        Vec3 center = client.player.getPosition(client.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        double y = center.y + HEIGHT;

        for (Strip strip : strips) {
            int color = fade(strip.pending() ? 0x50D02020 : 0x30FFFFFF, center,
                    (strip.x1() + strip.x2()) / 2.0, (strip.z1() + strip.z2()) / 2.0);

            if (color >>> 24 == 0) {
                continue;
            }

            Vec3 from = shrink(center, strip.x1(), y, strip.z1());
            Vec3 to = shrink(center, strip.x2(), y + 0.001, strip.z2());

            Gizmos.cuboid(new AABB(from, to), GizmoStyle.fill(color)).setAlwaysOnTop();
        }

        for (Edge edge : edges) {
            int color = fade(0xC0FFFFFF, center, (edge.x1() + edge.x2()) / 2.0, (edge.z1() + edge.z2()) / 2.0);

            if (color >>> 24 == 0) {
                continue;
            }

            Gizmos.line(shrink(center, edge.x1(), y, edge.z1()), shrink(center, edge.x2(), y, edge.z2()),
                    color, 1.5F).setAlwaysOnTop();
        }

        for (MapPayload.Dot dot : DungeonMapHud.map.dots()) {
            boolean self = dot.id().equals(client.player.getUUID());
            Vec3 at = self ? new Vec3(center.x, y, center.z)
                    : shrink(center, dot.x() + 0.5, y, dot.z() + 0.5);

            Gizmos.cuboid(AABB.ofSize(at, 0.12, 0.02, 0.12), GizmoStyle.fill(DungeonMapHud.color(dot.id())))
                    .setAlwaysOnTop();
        }
    }

    private static Vec3 shrink(Vec3 center, double x, double y, double z) {
        return new Vec3(center.x + (x - center.x) * SCALE, y, center.z + (z - center.z) * SCALE);
    }

    private static int fade(int color, Vec3 center, double x, double z) {
        double distance = Math.hypot(x - center.x, z - center.z);
        double amount = Math.clamp((FADE_END - distance) / (FADE_END - FADE_START), 0.0, 1.0);
        int alpha = (int) ((color >>> 24) * amount);

        return alpha << 24 | color & 0xFFFFFF;
    }
}