package net.eeebsiekat.dungeonry.network;

import java.util.List;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record BoardPayload(BlockPos pos, int level, int xp, int xpNeeded, List<Offer> offers)
        implements CustomPacketPayload {
    public static final int AVAILABLE = 0;
    public static final int ACTIVE = 1;
    public static final int COMPLETE = 2;
    public static final int LOCKED = 3;
    public static final int COOLDOWN = 4;

    public record Offer(String id, String name, String description, int progress, int goal,
                        int minXp, int maxXp, int status, int seconds) {
        static final StreamCodec<RegistryFriendlyByteBuf, Offer> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Offer::id,
                ByteBufCodecs.STRING_UTF8, Offer::name,
                ByteBufCodecs.STRING_UTF8, Offer::description,
                ByteBufCodecs.VAR_INT, Offer::progress,
                ByteBufCodecs.VAR_INT, Offer::goal,
                ByteBufCodecs.VAR_INT, Offer::minXp,
                ByteBufCodecs.VAR_INT, Offer::maxXp,
                ByteBufCodecs.VAR_INT, Offer::status,
                ByteBufCodecs.VAR_INT, Offer::seconds,
                Offer::new);
    }

    public static final Type<BoardPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "board"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BoardPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BoardPayload::pos,
            ByteBufCodecs.VAR_INT, BoardPayload::level,
            ByteBufCodecs.VAR_INT, BoardPayload::xp,
            ByteBufCodecs.VAR_INT, BoardPayload::xpNeeded,
            Offer.CODEC.apply(ByteBufCodecs.list()), BoardPayload::offers,
            BoardPayload::new);

    @Override
    public Type<BoardPayload> type() {
        return TYPE;
    }
}