package net.eeebsiekat.dungeonry.network;

import java.util.List;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public record ClearPayload(String dungeon, int doorLevel, int level, int xp, int gained,
                           boolean downed, List<ItemStack> loot) implements CustomPacketPayload {
    public static final Type<ClearPayload> TYPE = new Type<>(Dungeonry.id("dungeon_clear"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClearPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ClearPayload::dungeon,
            ByteBufCodecs.VAR_INT, ClearPayload::doorLevel,
            ByteBufCodecs.VAR_INT, ClearPayload::level,
            ByteBufCodecs.VAR_INT, ClearPayload::xp,
            ByteBufCodecs.VAR_INT, ClearPayload::gained,
            ByteBufCodecs.BOOL, ClearPayload::downed,
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), ClearPayload::loot,
            ClearPayload::new);

    @Override
    public Type<ClearPayload> type() {
        return TYPE;
    }
}