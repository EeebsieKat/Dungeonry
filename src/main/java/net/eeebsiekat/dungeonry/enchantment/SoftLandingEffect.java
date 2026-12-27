package net.eeebsiekat.dungeonry.enchantment;

import com.mojang.serialization.MapCodec;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record SoftLandingEffect() implements EnchantmentEntityEffect {
    public static final MapCodec<SoftLandingEffect> CODEC = MapCodec.unit(new SoftLandingEffect());

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 position) {
        SoftLanding.start(entity);
    }

    @Override
    public MapCodec<SoftLandingEffect> codec() {
        return CODEC;
    }
}