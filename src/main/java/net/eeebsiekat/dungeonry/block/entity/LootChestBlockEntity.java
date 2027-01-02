package net.eeebsiekat.dungeonry.block.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import net.eeebsiekat.dungeonry.Dungeonry;

public class LootChestBlockEntity extends BlockEntity {
    private static final Codec<List<UUID>> PLAYERS = UUIDUtil.CODEC.listOf();

    private final Set<UUID> opened = new HashSet<>();
    private float openness;
    private float previousOpenness;

    public LootChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LOOT_CHEST, pos, state);
    }

    public void open(ServerPlayer player, int tier) {
        if (!opened.add(player.getUUID())) {
            player.sendOverlayMessage(Component.literal("You already looted this"));
            return;
        }

        ServerLevel world = (ServerLevel) level;
        LootTable table = world.getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, Dungeonry.id("chests/tier" + tier)));
        LootParams params = new LootParams.Builder(world)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition))
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.CHEST);

        for (ItemStack stack : table.getRandomItems(params)) {
            player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
        }

        world.playSound(null, worldPosition, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.6F, 1.0F);
        setChanged();
        world.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public void clientTick(Level world) {
        boolean mine = world.players().stream()
                .anyMatch(player -> player.isLocalPlayer() && opened.contains(player.getUUID()));

        previousOpenness = openness;
        openness = Math.clamp(openness + (mine ? 0.1F : -0.1F), 0.0F, 1.0F);
    }

    public float openness(float partialTick) {
        return previousOpenness + (openness - previousOpenness) * partialTick;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("opened", PLAYERS, List.copyOf(opened));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        opened.clear();
        input.read("opened", PLAYERS).ifPresent(opened::addAll);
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