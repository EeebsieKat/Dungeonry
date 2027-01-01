package net.eeebsiekat.dungeonry.block.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

public final class ModBlockEntities {
    public static final BlockEntityType<DungeonDoorBlockEntity> DUNGEON_DOOR = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, Dungeonry.id("dungeon_door"),
            FabricBlockEntityTypeBuilder.create(DungeonDoorBlockEntity::new, ModBlocks.DUNGEON_DOOR).build());

    public static final BlockEntityType<WeaponRackBlockEntity> WEAPON_RACK = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, Dungeonry.id("weapon_rack"),
            FabricBlockEntityTypeBuilder.create(WeaponRackBlockEntity::new, ModBlocks.WEAPON_RACK).build());

    public static void register() {
        BlockEntityTypes.DECORATED_POT.addValidBlock(ModBlocks.DECO_POT);
    }
}