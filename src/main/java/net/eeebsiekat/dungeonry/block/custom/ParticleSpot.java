package net.eeebsiekat.dungeonry.block.custom;

import net.minecraft.core.particles.ParticleOptions;

public record ParticleSpot(double x, double y, double z, ParticleOptions particle, float chance) {
    public ParticleSpot {
        if (chance <= 0.0F || chance > 1.0F) {
            throw new IllegalArgumentException("chance MUST be be greater than 0 and less than 1");
        }
    }

    public ParticleSpot(double x, double y, double z, ParticleOptions particle) {
        this(x, y, z, particle, 1.0F);
    }
}