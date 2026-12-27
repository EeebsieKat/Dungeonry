package net.eeebsiekat.dungeonry.block.custom;

import net.eeebsiekat.dungeonry.block.entity.DungeonDoorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DungeonDoorBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final IntegerProperty COL = IntegerProperty.create("col", 0, 4);
    public static final IntegerProperty ROW = IntegerProperty.create("row", 0, 3);

    public DungeonDoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(OPEN, false).setValue(COL, 2).setValue(ROW, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, COL, ROW);
    }

    public static BlockPos part(BlockPos controller, Direction facing, int col, int row) {
        return controller.relative(facing.getClockWise(), col - 2).above(row);
    }

    private static BlockPos controller(BlockPos pos, BlockState state) {
        return pos.relative(state.getValue(FACING).getClockWise(), 2 - state.getValue(COL))
                .below(state.getValue(ROW));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean doorway = state.getValue(COL) >= 1 && state.getValue(COL) <= 3 && state.getValue(ROW) <= 2;

        if (!doorway) {
            return Shapes.block();
        }

        if (state.getValue(OPEN)) {
            return Shapes.empty();
        }

        return state.getValue(FACING).getAxis() == Direction.Axis.Z
                ? Block.box(0, 0, 6, 16, 16, 10)
                : Block.box(6, 0, 0, 10, 16, 16);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(COL) == 2 && state.getValue(ROW) == 0 ? new DungeonDoorBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (world, pos, blockState, entity) -> {
            if (entity instanceof DungeonDoorBlockEntity door) {
                door.tick(world, pos, blockState);
            }
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(controller(pos, state)) instanceof DungeonDoorBlockEntity door) {
            door.tryOpen(serverPlayer);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BlockPos base = controller(pos, state);

            for (int col = 0; col <= 4; col++) {
                for (int row = 0; row <= 3; row++) {
                    BlockPos other = part(base, state.getValue(FACING), col, row);

                    if (!other.equals(pos) && level.getBlockState(other).is(this)) {
                        level.setBlock(other, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }

        return super.playerWillDestroy(level, pos, state, player);
    }
}