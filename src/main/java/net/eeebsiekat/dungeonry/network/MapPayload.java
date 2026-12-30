package net.eeebsiekat.dungeonry.network;

import java.util.List;
import java.util.UUID;

import io.netty.buffer.ByteBuf;
import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MapPayload(List<Room> rooms, List<Dot> dots, boolean canLeave, String button) implements CustomPacketPayload {
    public record Room(int x, int z, int width, int depth, boolean pending) {
        static final StreamCodec<ByteBuf, Room> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Room::x,
                ByteBufCodecs.VAR_INT, Room::z,
                ByteBufCodecs.VAR_INT, Room::width,
                ByteBufCodecs.VAR_INT, Room::depth,
                ByteBufCodecs.BOOL, Room::pending,
                Room::new);
    }

    public record Dot(UUID id, int x, int z) {
        static final StreamCodec<ByteBuf, Dot> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Dot::id,
                ByteBufCodecs.VAR_INT, Dot::x,
                ByteBufCodecs.VAR_INT, Dot::z,
                Dot::new);
    }

    public static final MapPayload EMPTY = new MapPayload(List.of(), List.of(), false, "");

    public static final Type<MapPayload> TYPE = new Type<>(Dungeonry.id("dungeon_map"));

    public static final StreamCodec<ByteBuf, MapPayload> CODEC = StreamCodec.composite(
            Room.CODEC.apply(ByteBufCodecs.list()), MapPayload::rooms,
            Dot.CODEC.apply(ByteBufCodecs.list()), MapPayload::dots,
            ByteBufCodecs.BOOL, MapPayload::canLeave,
            ByteBufCodecs.STRING_UTF8, MapPayload::button,
            MapPayload::new);

    @Override
    public Type<MapPayload> type() {
        return TYPE;
    }
}