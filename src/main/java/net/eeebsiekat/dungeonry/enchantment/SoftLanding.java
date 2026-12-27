package net.eeebsiekat.dungeonry.enchantment;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class SoftLanding {
    private static final int SETTLE_TICKS = 10;

    private static final class Launch {
        final double y;
        int groundTicks;

        Launch(double y) {
            this.y = y;
        }
    }

    private static final Map<Entity, Launch> LAUNCHES = new IdentityHashMap<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(SoftLanding::tick);
    }

    public static void start(Entity entity) {
        Launch old = LAUNCHES.get(entity);
        Launch launch = new Launch(old == null ? entity.getY() : old.y);
        LAUNCHES.put(entity, launch);
    }

    public static double adjust(Entity entity, double fallDistance) {
        Launch launch = LAUNCHES.get(entity);

        if (launch == null) {
            return fallDistance;
        }

        double adjusted = Math.max(0, Math.min(fallDistance, launch.y - entity.getY()));
        return adjusted;
    }

    private static void tick(MinecraftServer server) {
        LAUNCHES.entrySet().removeIf(entry -> isFinished(entry.getKey(), entry.getValue()));
    }

    private static boolean isFinished(Entity entity, Launch launch) {
        boolean supported = entity.onGround() || entity.isInWater() || entity instanceof LivingEntity living && living.onClimbable();
        launch.groundTicks = supported ? launch.groundTicks + 1 : 0;
        boolean finished = entity.isRemoved() || launch.groundTicks >= SETTLE_TICKS;

        return finished;
    }
}