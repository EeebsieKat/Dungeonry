package net.eeebsiekat.dungeonry.network;

import io.netty.buffer.ByteBuf;
import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record LeaveDungeonPayload() implements CustomPacketPayload {
    public static final LeaveDungeonPayload INSTANCE = new LeaveDungeonPayload();

    public static final Type<LeaveDungeonPayload> TYPE = new Type<>(Dungeonry.id("leave_dungeon"));

    public static final StreamCodec<ByteBuf, LeaveDungeonPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<LeaveDungeonPayload> type() {
        return TYPE;
    }
}