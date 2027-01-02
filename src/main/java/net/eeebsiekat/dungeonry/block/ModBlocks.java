package net.eeebsiekat.dungeonry.block;

import java.util.function.Function;

import net.eeebsiekat.dungeonry.block.custom.*;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WaterloggedTransparentBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.eeebsiekat.dungeonry.Dungeonry;

public final class ModBlocks {
    public static final Block BOUNTY_BOARD = register("bounty_board", BountyBoardBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .sound(BlockSoundSets.WOOD));

    public static final Block DUNGEON_DOOR = register("dungeon_door", DungeonDoorBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(-1.0F, 3600000.0F)
                    .noOcclusion()
                    .noLootTable());

    public static final Block WEAPON_RACK = register("weapon_rack", WeaponRackBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .sound(BlockSoundSets.WOOD)
                    .noOcclusion());

    //Deco
    public static final Block SHIPS_WHEEL = register("ships_wheel", ShipsWheelBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .sound(BlockSoundSets.WOOD)
                    .noOcclusion());

    public static final Block SHIPS_WHEEL_CHANDELIER = register("ships_wheel_chandelier",
            props -> new ChandelierBlock(props,
                    new ParticleSpot(8.0,  8.5, -3.0,   ParticleTypes.SMALL_FLAME, 0.8F),  // N
                    new ParticleSpot(15.78, 8.5,  0.22, ParticleTypes.SMALL_FLAME, 0.8F),  // NE
                    new ParticleSpot(19.0,  8.5,  8.0,  ParticleTypes.SMALL_FLAME, 0.8F),  // E
                    new ParticleSpot(15.78, 8.5, 15.78, ParticleTypes.SMALL_FLAME, 0.8F),  // SE
                    new ParticleSpot(8.0,  8.5, 19.0,   ParticleTypes.SMALL_FLAME, 0.8F),  // S
                    new ParticleSpot(0.22,  8.5, 15.78, ParticleTypes.SMALL_FLAME, 0.8F),  // SW
                    new ParticleSpot(-3.0,  8.5,  8.0,  ParticleTypes.SMALL_FLAME, 0.8F),  // W
                    new ParticleSpot(0.22,  8.5,  0.22, ParticleTypes.SMALL_FLAME, 0.8F)), // NW
            BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .sound(BlockSoundSets.WOOD)
                    .lightLevel(state -> state.getValue(ChandelierBlock.LIT) ? 15 : 0)
                    .noOcclusion());

    public static final Block LANTERN_CHANDELIER = register("lantern_chandelier",
            ChandelierBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .sound(BlockSoundSets.LANTERN)
                    .lightLevel(state -> state.getValue(ChandelierBlock.LIT) ? 15 : 0)
                    .noOcclusion());

    public static final Block DECO_POT = register("deco_pot", DecoPotBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(BlockSoundSets.DECORATED_POT)
                    .noOcclusion());

    public static final Block DUNGEON_LANTERN = register("dungeon_lantern", LanternBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(1.0F)
                    .sound(BlockSoundSets.LANTERN)
                    .lightLevel(state -> 15)
                    .noOcclusion()
                    .noCollision());

    public static final Block DUNGEON_SOUL_LANTERN = register("dungeon_soul_lantern", LanternBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(1.0F)
                    .sound(BlockSoundSets.LANTERN)
                    .lightLevel(state -> 10)
                    .noOcclusion()
                    .noCollision());

    public static final Block IRON_GRATE = register("iron_grate", WaterloggedTransparentBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(3.0F, 6.0F)
                    .sound(BlockSoundSets.IRON)
                    .noOcclusion());

    //Loot chests
    public static final Block LOOT_CHEST_TIER1 = lootChest(1);
    public static final Block LOOT_CHEST_TIER2 = lootChest(2);
    public static final Block LOOT_CHEST_TIER3 = lootChest(3);

    private static Block lootChest(int tier) {
        return register("loot_chest_tier" + tier, props -> new LootChestBlock(props, tier),
                BlockBehaviour.Properties.of()
                        .strength(-1.0F, 3600000.0F)
                        .sound(BlockSoundSets.WOOD)
                        .noOcclusion()
                        .noLootTable());
    }

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Dungeonry.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    public static void register() {
    }
}