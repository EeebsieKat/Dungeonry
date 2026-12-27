package net.eeebsiekat.dungeonry.network;

import java.util.List;
import java.util.UUID;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public record LobbyPayload(String dungeon, int requiredLevel, String leader, boolean canStart, List<Member> members) implements CustomPacketPayload {

    public record Member(UUID id, String name, int level, boolean joined, String problem,
                         List<ItemStack> equipment) {
        static final StreamCodec<RegistryFriendlyByteBuf, Member> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Member::id,
                ByteBufCodecs.STRING_UTF8, Member::name,
                ByteBufCodecs.VAR_INT, Member::level,
                ByteBufCodecs.BOOL, Member::joined,
                ByteBufCodecs.STRING_UTF8, Member::problem,
                ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), Member::equipment,
                Member::new);
    }

    public static final Type<LobbyPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "lobby"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LobbyPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, LobbyPayload::dungeon,
            ByteBufCodecs.VAR_INT, LobbyPayload::requiredLevel,
            ByteBufCodecs.STRING_UTF8, LobbyPayload::leader,
            ByteBufCodecs.BOOL, LobbyPayload::canStart,
            Member.CODEC.apply(ByteBufCodecs.list()), LobbyPayload::members,
            LobbyPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}