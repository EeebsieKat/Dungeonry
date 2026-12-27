package net.eeebsiekat.dungeonry.network;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record BoardActionPayload(BlockPos pos, String bountyId, boolean abandon) implements CustomPacketPayload {
    public static final Type<BoardActionPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "board_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BoardActionPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BoardActionPayload::pos,
            ByteBufCodecs.STRING_UTF8, BoardActionPayload::bountyId,
            ByteBufCodecs.BOOL, BoardActionPayload::abandon,
            BoardActionPayload::new);

    @Override
    public Type<BoardActionPayload> type() {
        return TYPE;
    }
}