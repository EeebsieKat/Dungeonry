package net.eeebsiekat.dungeonry.enchantment;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import net.eeebsiekat.dungeonry.Dungeonry;

public final class ModEnchantmentEffects {
    public static void register() {
        Registry.register(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE,
                Dungeonry.id("soft_landing"), SoftLandingEffect.CODEC);
    }
}