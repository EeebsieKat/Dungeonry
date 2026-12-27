package net.eeebsiekat.dungeonry.network;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record LobbyActionPayload(boolean start) implements CustomPacketPayload {
    public static final Type<LobbyActionPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "lobby_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LobbyActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, LobbyActionPayload::start,
            LobbyActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}