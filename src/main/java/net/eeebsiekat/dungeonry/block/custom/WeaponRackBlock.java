package net.eeebsiekat.dungeonry.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import net.eeebsiekat.dungeonry.block.entity.WeaponRackBlockEntity;
import net.eeebsiekat.dungeonry.tags.ModTags;

import java.util.Map;

public class WeaponRackBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);
    public static final BooleanProperty WALL = BooleanProperty.create("wall");
    private static final Map<Direction, VoxelShape> WALL_SHAPES =
            Shapes.rotateHorizontal(Block.box(0, 0, 11, 16, 16, 16));

    public WeaponRackBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WALL, false));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WeaponRackBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModTags.RACKABLE) || !(level.getBlockEntity(pos) instanceof WeaponRackBlockEntity rack)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        int aimed = aimedSlot(state, pos, hit);

        for (int i = 0; i < slotCount(state); i++) {
            int slot = aimed ^ i;

            if (rack.get(slot).isEmpty()) {
                if (!level.isClientSide()) {
                    rack.set(slot, stack.copyWithCount(1));

                    if (!player.hasInfiniteMaterials()) {
                        stack.shrink(1);
                    }
                }

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()
                || !(level.getBlockEntity(pos) instanceof WeaponRackBlockEntity rack)) {
            return InteractionResult.PASS;
        }

        int aimed = aimedSlot(state, pos, hit);

        for (int i = 0; i < slotCount(state); i++) {
            int slot = aimed ^ i;

            if (!rack.get(slot).isEmpty()) {
                if (!level.isClientSide()) {
                    ItemStack taken = rack.get(slot);
                    rack.set(slot, ItemStack.EMPTY);
                    player.getInventory().placeItemBackInInventory(taken, Prediction.SERVER_ONLY);
                }

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    private static int slotCount(BlockState state) {
        return state.getValue(WALL) ? 2 : WeaponRackBlockEntity.SLOTS;
    }

    private static int aimedSlot(BlockState state, BlockPos pos, BlockHitResult hit) {
        Vec3 offset = hit.getLocation().subtract(Vec3.atCenterOf(pos));

        if (state.getValue(WALL)) {
            return offset.y > 0 ? 1 : 0;
        }

        Direction facing = state.getValue(FACING);
        boolean front = offset.x * facing.getStepX() + offset.z * facing.getStepZ() > 0;
        boolean upper = offset.y > -1.0 / 16;

        return (front ? 0 : 2) + (upper ? 1 : 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WALL);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        boolean wall = face.getAxis().isHorizontal();

        return this.defaultBlockState()
                .setValue(WALL, wall)
                .setValue(FACING, wall ? face : context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(WALL) ? WALL_SHAPES.get(state.getValue(FACING)) : SHAPE;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}