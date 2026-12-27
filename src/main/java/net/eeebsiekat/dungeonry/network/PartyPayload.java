package net.eeebsiekat.dungeonry.network;

import java.util.List;
import java.util.UUID;

import net.eeebsiekat.badgelib.Badge;
import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

public record PartyPayload(List<Member> members) implements CustomPacketPayload {
    public record Member(UUID id, String name, float health, float maxHealth,
                         List<Badge> badges, List<ItemStack> armor, List<MobEffectInstance> effects) {
        static final StreamCodec<RegistryFriendlyByteBuf, Member> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Member::id,
                ByteBufCodecs.STRING_UTF8, Member::name,
                ByteBufCodecs.FLOAT, Member::health,
                ByteBufCodecs.FLOAT, Member::maxHealth,
                Badge.STREAM_CODEC.apply(ByteBufCodecs.list()), Member::badges,
                ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), Member::armor,
                MobEffectInstance.STREAM_CODEC.apply(ByteBufCodecs.list()), Member::effects,
                Member::new);
    }

    public static final Type<PartyPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "party"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PartyPayload> CODEC = StreamCodec.composite(
            Member.CODEC.apply(ByteBufCodecs.list()), PartyPayload::members,
            PartyPayload::new);

    @Override
    public Type<PartyPayload> type() {
        return TYPE;
    }
}