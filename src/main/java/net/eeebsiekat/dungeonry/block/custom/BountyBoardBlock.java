package net.eeebsiekat.dungeonry.block.custom;

import net.eeebsiekat.dungeonry.bounty.Bounties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class BountyBoardBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final Map<Direction, VoxelShape> SHAPES = buildShapes();

    public BountyBoardBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    private static VoxelShape makeNorthShape() {
        VoxelShape shape = Shapes.empty();

        shape = Shapes.join(shape, Block.box(-8, 0, 7, -6, 8, 9), BooleanOp.OR);
        shape = Shapes.join(shape, Block.box(22, 0, 7, 24, 8, 9), BooleanOp.OR);

        shape = Shapes.join(shape, Block.box(22, 8, 7, 24, 28, 8), BooleanOp.OR);
        shape = Shapes.join(shape, Block.box(-8, 8, 7, -6, 28, 8), BooleanOp.OR);
        shape = Shapes.join(shape, Block.box(-6, 26, 7, 22, 28, 8), BooleanOp.OR);
        shape = Shapes.join(shape, Block.box(-6, 8, 7, 22, 10, 8), BooleanOp.OR);

        shape = Shapes.join(shape, Block.box(-8, 8, 8, 24, 28, 9), BooleanOp.OR);

        shape = Shapes.join(shape, Block.box(-10, 24.9385, 0.8436, 26, 30.6131, 10.8478), BooleanOp.OR);

        return shape.optimize();
    }

    private static Map<Direction, VoxelShape> buildShapes() {
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        VoxelShape north = makeNorthShape();
        VoxelShape east = rotateClockwise(north);
        VoxelShape south = rotateClockwise(east);
        VoxelShape west = rotateClockwise(south);

        map.put(Direction.NORTH, north);
        map.put(Direction.EAST, east);
        map.put(Direction.SOUTH, south);
        map.put(Direction.WEST, west);
        return map;
    }

    private static VoxelShape rotateClockwise(VoxelShape source) {
        VoxelShape[] buffer = new VoxelShape[]{Shapes.empty()};
        source.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            double rMinX = 1.0 - maxZ;
            double rMaxX = 1.0 - minZ;
            VoxelShape rotated = Shapes.box(rMinX, minY, minX, rMaxX, maxY, maxX);
            buffer[0] = Shapes.or(buffer[0], rotated);
        });
        return buffer[0].optimize();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) {
            Bounties.open(serverPlayer, pos);
        }

        return InteractionResult.SUCCESS;
    }
}