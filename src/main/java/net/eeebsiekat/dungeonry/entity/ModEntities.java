package net.eeebsiekat.dungeonry.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.entity.custom.PracticeDummy;

public final class ModEntities {
    public static final EntityType<PracticeDummy> PRACTICE_DUMMY = register("practice_dummy",
            EntityType.Builder.<PracticeDummy>of(PracticeDummy::new, MobCategory.MISC).sized(0.6F, 2.0F));

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(
            String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Dungeonry.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(PRACTICE_DUMMY, PracticeDummy.createAttributes());
    }
}