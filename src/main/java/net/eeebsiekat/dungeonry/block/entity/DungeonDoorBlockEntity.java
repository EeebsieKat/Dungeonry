package net.eeebsiekat.dungeonry.block.entity;

import net.eeebsiekat.dungeonry.dungeon.DungeonLobby;
import net.eeebsiekat.dungeonry.dungeon.DungeonTypes;
import net.eeebsiekat.dungeonry.dungeon.Dungeons;
import net.eeebsiekat.dungeonry.level.Levels;
import net.eeebsiekat.dungeonry.block.ModBlocks;
import net.eeebsiekat.dungeonry.block.custom.DungeonDoorBlock;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DungeonDoorBlockEntity extends BlockEntity {
    private static final int OPEN_TICKS = 200;

    private String dungeon = "";
    private int requiredLevel = 1;

    private int openTicks;

    private float openness;
    private float previousOpenness;

    public DungeonDoorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DUNGEON_DOOR, pos, state);
    }

    public void setup(String dungeon, int requiredLevel) {
        this.dungeon = dungeon;
        this.requiredLevel = requiredLevel;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public int requiredLevel() {
        return requiredLevel;
    }

    public float openness(float partialTick) {
        return previousOpenness + (openness - previousOpenness) * partialTick;
    }

    public void tryOpen(ServerPlayer player) {
        DungeonTypes.Type type = DungeonTypes.byId(dungeon);

        if (getBlockState().getValue(DungeonDoorBlock.OPEN)) {
            return;
        }

        if (type == null) {
            say(player, "This door leads nowhere");
        } else if (Levels.get(player) < requiredLevel) {
            say(player, "You need a " + Levels.cardName(requiredLevel) + " card");
        } else {
            openTicks = OPEN_TICKS;
            setOpen(true);
            level.playSound(null, worldPosition, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.6F);
            say(player, type.name() + " is open");
        }
    }

    public void tick(Level world, BlockPos pos, BlockState state) {
        boolean open = state.getValue(DungeonDoorBlock.OPEN);

        if (world.isClientSide()) {
            previousOpenness = openness;
            openness = Math.clamp(openness + (open ? 0.08F : -0.08F), 0.0F, 1.0F);
            return;
        }

        if (!open) {
            return;
        }

        if (--openTicks <= 0) {
            setOpen(false);
            level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.6F);
            return;
        }

        boolean alongX = state.getValue(DungeonDoorBlock.FACING).getAxis() == Direction.Axis.Z;
        AABB doorway = alongX
                ? new AABB(pos.getX() - 1, pos.getY(), pos.getZ() + 0.25, pos.getX() + 2, pos.getY() + 3, pos.getZ() + 0.75)
                : new AABB(pos.getX() + 0.25, pos.getY(), pos.getZ() - 1, pos.getX() + 0.75, pos.getY() + 3, pos.getZ() + 2);

        for (ServerPlayer player : world.getEntitiesOfClass(ServerPlayer.class, doorway)) {
            enter(player, state.getValue(DungeonDoorBlock.FACING));
        }
    }

    private void enter(ServerPlayer player, Direction facing) {
        Vec3 front = Vec3.atBottomCenterOf(worldPosition.relative(facing, 2));
        String refusal = DungeonLobby.join(player, GlobalPos.of(level.dimension(), worldPosition),
                dungeon, requiredLevel);

        Dungeons.teleport(player, player.level(), front, facing.toYRot());

        if (refusal != null) {
            say(player, refusal);
        }
    }

    private void setOpen(boolean open) {
        Direction facing = getBlockState().getValue(DungeonDoorBlock.FACING);

        for (int col = 0; col <= 4; col++) {
            for (int row = 0; row <= 3; row++) {
                BlockPos part = DungeonDoorBlock.part(worldPosition, facing, col, row);
                BlockState state = level.getBlockState(part);

                if (state.is(ModBlocks.DUNGEON_DOOR)) {
                    level.setBlock(part, state.setValue(DungeonDoorBlock.OPEN, open), Block.UPDATE_ALL);
                }
            }
        }
    }

    private static void say(ServerPlayer player, String message) {
        player.sendOverlayMessage(Component.literal(message));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("dungeon", dungeon);
        output.putInt("required_level", requiredLevel);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        dungeon = input.getStringOr("dungeon", "");
        requiredLevel = input.getIntOr("required_level", 1);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }
}