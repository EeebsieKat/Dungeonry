package net.eeebsiekat.dungeonry.block.entity;

import net.eeebsiekat.dungeonry.dungeon.DungeonLobby;
import net.eeebsiekat.dungeonry.dungeon.DungeonTypes;
import net.eeebsiekat.dungeonry.dungeon.Dungeons;
import net.eeebsiekat.dungeonry.item.ModItems;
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
import net.minecraft.world.item.ItemStack;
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

    private long lockedUntil;
    private boolean busy;

    public DungeonDoorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DUNGEON_DOOR, pos, state);
    }

    public void setup(String dungeon, int requiredLevel) {
        lockedUntil = 0;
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

        GlobalPos here = GlobalPos.of(level.dimension(), worldPosition);
        boolean returning = Dungeons.canReturn(player, here);

        if (type == null) {
            say(player, "This door leads nowhere");
        } else if (returning && player.isShiftKeyDown() && Dungeons.abandon(here)) {
            say(player, "Run abandoned");
        } else if (!returning && Levels.get(player) < requiredLevel) {
            say(player, "You need a " + Levels.cardName(requiredLevel) + " card");
        } else if (!returning && isLocked() && !useKey(player)) {
            say(player, lockMessage());
        } else {
            openTicks = OPEN_TICKS;
            setOpen(true);
            level.playSound(null, worldPosition, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.6F);
            say(player, returning ? "Your run is waiting. Sneak and right-click to abandon it"
                    : type.name() + " is open");
        }
    }

    private boolean useKey(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();

        if (busy || Dungeons.isDoorBusy(GlobalPos.of(level.dimension(), worldPosition))
                || !held.is(ModItems.DUNGEON_KEY)) {
            return false;
        }

        if (!player.hasInfiniteMaterials()) {
            held.shrink(1);
        }

        lockedUntil = 0;
        sync();
        return true;
    }

    public void tick(Level world, BlockPos pos, BlockState state) {
        boolean open = state.getValue(DungeonDoorBlock.OPEN);

        if (world.isClientSide()) {
            previousOpenness = openness;
            openness = Math.clamp(openness + (open ? 0.08F : -0.08F), 0.0F, 1.0F);
            return;
        }

        if (world.getGameTime() % 20 == 0) {
            boolean now = Dungeons.isDoorBusy(GlobalPos.of(world.dimension(), pos));

            if (now != busy) {
                busy = now;
                sync();

                if (now && open) {
                    setOpen(false);
                    return;
                }
            }
        }

        if (open && world.getGameTime() < lockedUntil) {
            setOpen(false);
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
        GlobalPos here = GlobalPos.of(level.dimension(), worldPosition);
        Vec3 front = Vec3.atBottomCenterOf(worldPosition.relative(facing, 2));

        if (Dungeons.canReturn(player, here)) {
            Dungeons.rejoin(player, here, front, facing.toYRot());
            return;
        }

        if (isLocked() || Dungeons.isDoorBusy(here)) {
            return;
        }

        String refusal = DungeonLobby.join(player, here, dungeon, requiredLevel);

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
        output.putLong("locked_until", lockedUntil);
        output.putBoolean("busy", busy);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        dungeon = input.getStringOr("dungeon", "");
        requiredLevel = input.getIntOr("required_level", 1);
        lockedUntil = input.getLongOr("locked_until", 0L);
        busy = input.getBooleanOr("busy", false);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    public boolean isLocked() {
        return level != null && (busy || level.getGameTime() < lockedUntil);
    }

    public int secondsLeft() {
        long ticks = level == null ? 0 : lockedUntil - level.getGameTime();
        return ticks > 0 ? (int) ((ticks + 19) / 20) : 0;
    }

    public void lock(long ticks) {
        lockedUntil = level.getGameTime() + ticks;
        busy = false;
        sync();
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private String lockMessage() {
        int seconds = secondsLeft();
        return seconds == 0 ? "A group is inside"
                : String.format("The door is locked (%d:%02d)", seconds / 60, seconds % 60);
    }
}