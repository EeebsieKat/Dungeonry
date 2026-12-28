package net.eeebsiekat.dungeonry.dungeon;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import net.eeebsiekat.dungeonry.Dungeonry;

final class DungeonLoops {
    private static final Identifier DOOR = Dungeonry.id("door");
    private static final Identifier HALL = Dungeonry.id("cistern/hall");
    private static final Identifier CORNER = Dungeonry.id("cistern/corner");
    private static final int MAX_LOOPS = 6;
    private static final int MAX_LENGTH = 40;

    private record Door(JigsawBlockEntity jigsaw, BlockPos pos, Direction front) {}

    // corner is null for a straight tunnel
    private record Link(Door a, Door b, int slicesA, int slicesB, BlockPos corner) {}

    /** Tunnels between open doors, and returns the doors that are still open. */
    static List<JigsawBlockEntity> connect(ServerLevel level, List<JigsawBlockEntity> openDoors) {
        List<Door> doors = openDoors.stream()
                .filter(jigsaw -> jigsaw.getName().equals(DOOR))
                .map(jigsaw -> new Door(jigsaw, jigsaw.getBlockPos(),
                        level.getBlockState(jigsaw.getBlockPos()).getValue(JigsawBlock.ORIENTATION).front()))
                .toList();

        List<Link> links = new ArrayList<>();

        for (int i = 0; i < doors.size(); i++) {
            for (int j = i + 1; j < doors.size(); j++) {
                Link link = plan(doors.get(i), doors.get(j));

                if (link != null) {
                    links.add(link);
                }
            }
        }

        // Shortest first, so we get tidy loops instead of long sprawling ones
        links.sort(Comparator.comparingInt(link -> link.slicesA() + link.slicesB()));

        StructureTemplate hall = level.getServer().getStructureTemplateManager().get(HALL).orElseThrow();
        StructureTemplate corner = level.getServer().getStructureTemplateManager().get(CORNER).orElseThrow();
        List<JigsawBlockEntity> remaining = new ArrayList<>(openDoors);
        int made = 0;

        for (Link link : links) {
            if (made >= MAX_LOOPS) {
                break;
            }

            if (!remaining.contains(link.a().jigsaw()) || !remaining.contains(link.b().jigsaw())
                    || !isFree(level, link)) {
                continue;
            }

            buildStraight(level, hall, link.a(), link.slicesA());
            buildStraight(level, hall, link.b(), link.slicesB());

            if (link.corner() != null) {
                buildCorner(level, corner, link);
            }

            remaining.remove(link.a().jigsaw());
            remaining.remove(link.b().jigsaw());
            made++;
        }

        return remaining;
    }

    private static Link plan(Door a, Door b) {
        if (a.pos().getY() != b.pos().getY()) {
            return null;
        }

        int ahead = distance(a.pos(), b.pos(), a.front());

        if (b.front() == a.front().getOpposite()) {
            int sideways = distance(a.pos(), b.pos(), a.front().getClockWise());

            if (sideways == 0 && ahead >= 2 && ahead <= MAX_LENGTH) {
                return new Link(a, b, ahead - 1, 0, null);
            }
        } else if (b.front().getAxis() != a.front().getAxis()) {
            int back = distance(b.pos(), a.pos(), b.front());

            if (ahead >= 4 && back >= 4 && ahead + back <= MAX_LENGTH) {
                return new Link(a, b, ahead - 4, back - 4, a.pos().relative(a.front(), ahead));
            }
        }

        return null;
    }

    private static int distance(BlockPos from, BlockPos to, Direction direction) {
        return (to.getX() - from.getX()) * direction.getStepX()
                + (to.getZ() - from.getZ()) * direction.getStepZ();
    }

    private static boolean isFree(ServerLevel level, Link link) {
        if (!isStraightFree(level, link.a(), link.slicesA())
                || !isStraightFree(level, link.b(), link.slicesB())) {
            return false;
        }

        return link.corner() == null
                || isAir(level, link.corner().offset(-3, 0, -3), link.corner().offset(3, 5, 3));
    }

    private static boolean isStraightFree(ServerLevel level, Door door, int slices) {
        Direction side = door.front().getClockWise();

        for (int i = 1; i <= slices; i++) {
            BlockPos center = door.pos().relative(door.front(), i);

            if (!isAir(level, center.relative(side, -3), center.relative(side, 3).above(5))) {
                return false;
            }
        }

        return true;
    }

    private static boolean isAir(ServerLevel level, BlockPos from, BlockPos to) {
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            if (!level.getBlockState(pos).isAir()) {
                return false;
            }
        }

        return true;
    }

    private static void buildStraight(ServerLevel level, StructureTemplate hall, Door door, int slices) {
        Direction side = door.front().getClockWise();
        Rotation rotation = door.front().getAxis() == Direction.Axis.Z ? Rotation.NONE : Rotation.CLOCKWISE_90;

        for (int i = 1; i <= slices; i++) {
            BlockPos center = door.pos().relative(door.front(), i);
            // Slice 4 of the hall has the lantern, slice 1 is plain
            int slice = i % 6 == 3 ? 4 : 1;

            StructurePlaceSettings settings = new StructurePlaceSettings()
                    .setRotation(rotation)
                    .setBoundingBox(BoundingBox.fromCorners(center.relative(side, -3),
                            center.relative(side, 3).above(5)));
            BlockPos origin = center.subtract(
                    StructureTemplate.calculateRelativePosition(settings, new BlockPos(3, 0, slice)));

            hall.placeInWorld(level, origin, origin, settings, level.getRandom(), Block.UPDATE_CLIENTS);
        }
    }

    private static void buildCorner(ServerLevel level, StructureTemplate corner, Link link) {
        Direction toA = link.a().front().getOpposite();
        Direction toB = link.b().front().getOpposite();

        for (Rotation rotation : Rotation.values()) {
            // corner.nbt has its doors on the north and east
            Direction first = rotation.rotate(Direction.NORTH);
            Direction second = rotation.rotate(Direction.EAST);

            if (!(first == toA && second == toB) && !(first == toB && second == toA)) {
                continue;
            }

            StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation);
            BlockPos origin = link.corner().subtract(
                    StructureTemplate.calculateRelativePosition(settings, new BlockPos(3, 0, 3)));

            corner.placeInWorld(level, origin, origin, settings, level.getRandom(), Block.UPDATE_CLIENTS);

            // Replace the corner's own jigsaws
            level.setBlock(link.corner().relative(toA, 3), Blocks.MUD_BRICKS.defaultBlockState(),
                    Block.UPDATE_CLIENTS);
            level.setBlock(link.corner().relative(toB, 3), Blocks.MUD_BRICKS.defaultBlockState(),
                    Block.UPDATE_CLIENTS);
            return;
        }
    }
}