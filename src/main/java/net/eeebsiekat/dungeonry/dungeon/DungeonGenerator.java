package net.eeebsiekat.dungeonry.dungeon;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

import net.eeebsiekat.dungeonry.Dungeonry;

final class DungeonGenerator {
    private static final Identifier START = Dungeonry.id("start");
    private static final Identifier CAP = Dungeonry.id("cistern/cap");
    private static final Identifier SEWER_CAP = Dungeonry.id("cistern/sewer_cap");
    private static final BlockPos CAP_ANCHOR = new BlockPos(3, 0, 1);
    private static final BlockPos SEWER_CAP_ANCHOR = CAP_ANCHOR;
    private static final int DEPTH = 20;
    private static final int CHUNK_RADIUS = 9;

    static Vec3 generate(ServerLevel level, Holder<StructureTemplatePool> pool, BlockPos origin) {
        if (!JigsawPlacement.generateJigsaw(level, pool, START, DEPTH, origin, true)) {
            return null;
        }

        List<JigsawBlockEntity> jigsaws = findJigsaws(level, origin);

        // Find every open door before changing any blocks
        List<BlockPos> openDoors = jigsaws.stream()
                .map(BlockEntity::getBlockPos)
                .filter(pos -> isOpen(level, pos))
                .toList();

        Vec3 spawn = null;

        for (JigsawBlockEntity jigsaw : jigsaws) {
            BlockPos pos = jigsaw.getBlockPos();

            if (jigsaw.getName().equals(START)) {
                spawn = Vec3.atBottomCenterOf(pos.above(2));
            }
        }

        StructureTemplate cap = level.getServer().getStructureTemplateManager().get(CAP).orElseThrow();
        StructureTemplate sewerCap = level.getServer().getStructureTemplateManager().get(SEWER_CAP).orElseThrow();

        for (BlockPos pos : openDoors) {
            placeCap(level, cap, pos);
        }

        for (JigsawBlockEntity jigsaw : jigsaws) {
            Block finalBlock = BuiltInRegistries.BLOCK.getValue(Identifier.parse(jigsaw.getFinalState()));
            level.setBlock(jigsaw.getBlockPos(), finalBlock.defaultBlockState(), Block.UPDATE_CLIENTS);
        }

        return spawn;
    }

    private static List<JigsawBlockEntity> findJigsaws(ServerLevel level, BlockPos origin) {
        List<JigsawBlockEntity> found = new ArrayList<>();
        int centerX = SectionPos.blockToSectionCoord(origin.getX());
        int centerZ = SectionPos.blockToSectionCoord(origin.getZ());

        for (int x = -CHUNK_RADIUS; x <= CHUNK_RADIUS; x++) {
            for (int z = -CHUNK_RADIUS; z <= CHUNK_RADIUS; z++) {
                for (BlockEntity entity : level.getChunk(centerX + x, centerZ + z).getBlockEntities().values()) {
                    if (entity instanceof JigsawBlockEntity jigsaw) {
                        found.add(jigsaw);
                    }
                }
            }
        }

        return found;
    }

    private static boolean isOpen(ServerLevel level, BlockPos pos) {
        Direction front = level.getBlockState(pos).getValue(JigsawBlock.ORIENTATION).front();

        if (front.getAxis().isVertical()) {
            return false;
        }

        BlockState outside = level.getBlockState(pos.relative(front));

        return !outside.is(Blocks.JIGSAW)
                || outside.getValue(JigsawBlock.ORIENTATION).front() != front.getOpposite();
    }

    private static void placeCap(ServerLevel level, StructureTemplate cap, BlockPos door) {
        Direction front = level.getBlockState(door).getValue(JigsawBlock.ORIENTATION).front();

        Rotation rotation = switch (front) {
            case WEST -> Rotation.CLOCKWISE_90;
            case NORTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };

        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation);
        BlockPos corner = door.subtract(StructureTemplate.calculateRelativePosition(settings, CAP_ANCHOR));
        cap.placeInWorld(level, corner, corner, settings, level.getRandom(), Block.UPDATE_CLIENTS);

        level.setBlock(door.relative(front.getOpposite()), Blocks.MUD_BRICKS.defaultBlockState(),
                Block.UPDATE_CLIENTS);
    }
}