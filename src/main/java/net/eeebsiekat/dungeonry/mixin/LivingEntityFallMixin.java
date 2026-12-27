package net.eeebsiekat.dungeonry.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.world.entity.LivingEntity;

import net.eeebsiekat.dungeonry.enchantment.SoftLanding;

@Mixin(LivingEntity.class)
abstract class LivingEntityFallMixin {
    @ModifyVariable(method = "causeFallDamage(DFLnet/minecraft/world/damagesource/DamageSource;)Z",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double dungeonry$softLanding(double fallDistance) {
        return SoftLanding.adjust((LivingEntity) (Object) this, fallDistance);
    }
}