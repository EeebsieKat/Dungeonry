package net.eeebsiekat.dungeonry.dungeon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.eeebsiekat.dungeonry.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

import net.eeebsiekat.dungeonry.Dungeonry;

final class DungeonGenerator {
    private static final Identifier START = Dungeonry.id("start");
    private static final Identifier SEWER = Dungeonry.id("sewer");
    private static final int[] DEPTH = {12, 20, 25};
    private static final int[] MIN_SPAWNERS = {8, 30, 65};
    private static final int[] MAX_SPAWNERS = {30, 65, 100};
    private static final int CHUNK_RADIUS = 9;

    private static final String[] SHERDS = {
            "angler", "archer", "arms_up", "blade", "brewer", "burn", "danger", "explorer",
            "friend", "heart", "heartbreak", "howl", "miner", "mourner", "plenty", "prize",
            "sheaf", "shelter", "skull", "snort", "flow", "guster", "scrape"
    };

    record Room(BoundingBox box, boolean sewer) {}

    record Size(int depth, int min, int max) {}

    static final Size FLOOR = new Size(10, 6, 20);

    record Layout(Vec3 spawn, List<Room> rooms, List<BlockPos> hole) {}

    static Size size(int tier) {
        return new Size(DEPTH[tier], MIN_SPAWNERS[tier], MAX_SPAWNERS[tier]);
    }

    static Identifier piece(Identifier start, String name) {
        String path = start.getPath();
        return start.withPath(path.substring(0, path.lastIndexOf('/') + 1) + name);
    }

    static Layout generate(ServerLevel level, Holder<StructureTemplatePool> pool, BlockPos origin, Identifier start, Size size, boolean drop) {
        List<JigsawBlockEntity> jigsaws;
        List<JigsawBlockEntity> openDoors;
        List<BoundingBox> boxes;
        List<BlockPos> hole = List.of();

        RoomRecorder.start(level);

        try {
            if (!JigsawPlacement.generateJigsaw(level, pool, START, size.depth(), origin, true)) {
                return null;
            }

            jigsaws = findJigsaws(level, origin);

            // Find every open door before changing any blocks
            openDoors = jigsaws.stream().filter(jigsaw -> isOpen(level, jigsaw.getBlockPos())).toList();
            openDoors = new ArrayList<>(DungeonLoops.connect(level, openDoors, start));

            if (drop) {
                StructureTemplate room = level.getServer().getStructureTemplateManager()
                        .get(piece(start, "drop")).orElse(null);
                hole = room == null ? null : placeDrop(level, room, openDoors, origin);

                if (hole == null) {
                    return null;
                }
            }
        } finally {
            boxes = RoomRecorder.stop();
        }

        Vec3 spawn = null;

        for (JigsawBlockEntity jigsaw : jigsaws) {
            if (jigsaw.getName().equals(START)) {
                spawn = Vec3.atBottomCenterOf(jigsaw.getBlockPos().above(2));
            }
        }

        List<Room> rooms = new ArrayList<>();

        for (BoundingBox box : boxes) {
            boolean sewer = jigsaws.stream().anyMatch(jigsaw ->
                    jigsaw.getName().equals(SEWER) && box.isInside(jigsaw.getBlockPos()));
            rooms.add(new Room(box, sewer));
        }

        for (JigsawBlockEntity jigsaw : openDoors) {
            if (!level.getBlockState(jigsaw.getBlockPos()).is(Blocks.JIGSAW)) {
                continue;
            }

            Identifier cap = piece(start, jigsaw.getName().equals(SEWER) ? "sewer_cap" : "cap");
            placeCap(level, level.getServer().getStructureTemplateManager().get(cap).orElseThrow(),
                    jigsaw.getBlockPos());
        }

        for (JigsawBlockEntity jigsaw : jigsaws) {
            setBlock(level, jigsaw.getBlockPos(), jigsaw.getFinalState());
        }

        List<BlockPos> spawners = findSpawners(level, origin);

        if (spawn == null || spawners.size() < size.min) {
            return null;
        }

        Collections.shuffle(spawners);

        for (int i = size.max; i < spawners.size(); i++) {
            level.setBlock(spawners.get(i), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }

        randomizePots(level, origin);

        return new Layout(spawn, rooms, hole);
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

    private static List<BlockPos> findSpawners(ServerLevel level, BlockPos origin) {
        List<BlockPos> found = new ArrayList<>();
        int centerX = SectionPos.blockToSectionCoord(origin.getX());
        int centerZ = SectionPos.blockToSectionCoord(origin.getZ());

        for (int x = -CHUNK_RADIUS; x <= CHUNK_RADIUS; x++) {
            for (int z = -CHUNK_RADIUS; z <= CHUNK_RADIUS; z++) {
                for (BlockEntity entity : level.getChunk(centerX + x, centerZ + z).getBlockEntities().values()) {
                    if (entity instanceof TrialSpawnerBlockEntity) {
                        found.add(entity.getBlockPos());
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

        return !outside.is(Blocks.JIGSAW) || outside.getValue(JigsawBlock.ORIENTATION).front() != front.getOpposite();
    }

    private static void placeCap(ServerLevel level, StructureTemplate cap, BlockPos door) {
        Direction front = level.getBlockState(door).getValue(JigsawBlock.ORIENTATION).front();

        StructureTemplate.StructureBlockInfo plug = cap
                .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)
                .getFirst();
        Direction capFront = plug.state().getValue(JigsawBlock.ORIENTATION).front();

        Rotation rotation = Arrays.stream(Rotation.values())
                .filter(r -> r.rotate(capFront) == front.getOpposite())
                .findFirst()
                .orElse(Rotation.NONE);
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation);

        BlockPos behind = plug.pos().relative(capFront.getOpposite());
        boolean thick = cap.getBoundingBox(new StructurePlaceSettings(), BlockPos.ZERO).isInside(behind);
        BlockPos anchor = thick ? behind : plug.pos();

        BlockPos corner = door.subtract(StructureTemplate.calculateRelativePosition(settings, anchor));
        cap.placeInWorld(level, corner, corner, settings, level.getRandom(), Block.UPDATE_CLIENTS);

        if (thick) {
            setBlock(level, door.relative(front.getOpposite()),
                    plug.nbt().getStringOr("final_state", "minecraft:air"));
        }
    }

    private static List<BlockPos> placeDrop(ServerLevel level, StructureTemplate room,
                                            List<JigsawBlockEntity> openDoors, BlockPos origin) {
        StructureTemplate.StructureBlockInfo plug = room
                .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)
                .getFirst();
        Direction roomFront = plug.state().getValue(JigsawBlock.ORIENTATION).front();

        List<JigsawBlockEntity> doors = new ArrayList<>(openDoors);
        doors.sort((a, b) -> Double.compare(b.getBlockPos().distSqr(origin), a.getBlockPos().distSqr(origin)));

        for (JigsawBlockEntity door : doors) {
            BlockPos pos = door.getBlockPos();

            if (door.getName().equals(SEWER) || !level.getBlockState(pos).is(Blocks.JIGSAW)) {
                continue;
            }

            Direction front = level.getBlockState(pos).getValue(JigsawBlock.ORIENTATION).front();
            Rotation rotation = Arrays.stream(Rotation.values())
                    .filter(r -> r.rotate(roomFront) == front.getOpposite())
                    .findFirst()
                    .orElse(Rotation.NONE);
            StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation);
            BlockPos corner = pos.relative(front)
                    .subtract(StructureTemplate.calculateRelativePosition(settings, plug.pos()));

            if (!BlockPos.betweenClosedStream(room.getBoundingBox(settings, corner))
                    .allMatch(spot -> level.getBlockState(spot).isAir())) {
                continue;
            }

            room.placeInWorld(level, corner, corner, settings, level.getRandom(), Block.UPDATE_CLIENTS);
            setBlock(level, pos.relative(front), plug.nbt().getStringOr("final_state", "minecraft:air"));
            openDoors.remove(door);

            return room.filterBlocks(corner, settings, ModBlocks.IRON_GRATE).stream()
                    .map(StructureTemplate.StructureBlockInfo::pos)
                    .toList();
        }

        return null;
    }

    private static void randomizePots(ServerLevel level, BlockPos origin) {
        int centerX = SectionPos.blockToSectionCoord(origin.getX());
        int centerZ = SectionPos.blockToSectionCoord(origin.getZ());

        for (int x = -CHUNK_RADIUS; x <= CHUNK_RADIUS; x++) {
            for (int z = -CHUNK_RADIUS; z <= CHUNK_RADIUS; z++) {
                for (BlockEntity entity : level.getChunk(centerX + x, centerZ + z).getBlockEntities().values()) {
                    if (entity instanceof DecoratedPotBlockEntity pot) {
                        randomize(level, pot);
                    }
                }
            }
        }
    }

    private static void randomize(ServerLevel level, DecoratedPotBlockEntity pot) {
        CompoundTag sherds = new CompoundTag();

        for (String face : new String[]{"back", "left", "right", "front"}) {
            String item = level.getRandom().nextBoolean() ? "minecraft:brick"
                    : "minecraft:" + SHERDS[level.getRandom().nextInt(SHERDS.length)] + "_pottery_sherd";

            CompoundTag stack = new CompoundTag();
            stack.putString("id", item);
            stack.putInt("count", 1);
            sherds.put(face, stack);
        }

        CompoundTag tag = new CompoundTag();
        tag.put("sherds", sherds);
        pot.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
        pot.setChanged();
    }

    private static void setBlock(ServerLevel level, BlockPos pos, String id) {
        Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(id));
        level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
    }
}