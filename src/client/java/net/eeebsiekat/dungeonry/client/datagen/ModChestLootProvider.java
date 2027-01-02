package net.eeebsiekat.dungeonry.client.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

import net.eeebsiekat.dungeonry.item.ModItems;

public class ModChestLootProvider extends DungeonLootProvider {
    public ModChestLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, LootContextParamSets.CHEST);
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(key("chests/tier1"), LootTable.lootTable()
                .withPool(pool(4,
                        stack(Items.BREAD, 5, 1, 4),
                        stack(Items.APPLE, 4, 1, 3),
                        stack(Items.ARROW, 4, 4, 12),
                        item(Items.STONE_SWORD, 2),
                        item(Items.STONE_AXE, 2),
                        item(Items.BOW, 1),
                        stack(Items.WIND_CHARGE, 2, 1, 4),
                        potion(Potions.WATER_BREATHING, 2))));

        output.accept(key("chests/tier2"), LootTable.lootTable()
                .withPool(pool(5,
                        stack(Items.COOKED_COD, 5, 2, 5),
                        stack(Items.ARROW, 4, 8, 16),
                        item(Items.IRON_SWORD, 2),
                        item(Items.CROSSBOW, 1),
                        stack(Items.WIND_CHARGE, 3, 2, 6),
                        potion(Potions.WATER_BREATHING, 3),
                        potion(Potions.HEALING, 2),
                        item(Items.GOLDEN_APPLE, 1)))
                .withPool(key(0.005F)));

        output.accept(key("chests/tier3"), LootTable.lootTable()
                .withPool(pool(6,
                        stack(Items.COOKED_BEEF, 5, 3, 6),
                        stack(Items.SPECTRAL_ARROW, 3, 6, 16),
                        item(Items.IRON_AXE, 2),
                        item(Items.TRIDENT, 1),
                        stack(Items.WIND_CHARGE, 3, 4, 10),
                        potion(Potions.LONG_WATER_BREATHING, 3),
                        potion(Items.SPLASH_POTION, Potions.STRONG_HEALING, 2),
                        item(Items.GOLDEN_APPLE, 2)))
                .withPool(key(0.01F)));

        output.accept(key("spawners/tier1"), LootTable.lootTable()
                .withPool(pool(1,
                        stack(Items.BREAD, 5, 1, 2),
                        stack(Items.ARROW, 4, 2, 6),
                        stack(Items.APPLE, 3, 1, 2),
                        potion(Potions.HEALING, 1))));

        output.accept(key("spawners/tier2"), LootTable.lootTable()
                .withPool(pool(1,
                        stack(Items.COOKED_COD, 5, 1, 3),
                        stack(Items.ARROW, 4, 4, 8),
                        stack(Items.WIND_CHARGE, 2, 1, 3),
                        potion(Potions.HEALING, 2),
                        item(Items.GOLDEN_APPLE, 1))));

        output.accept(key("spawners/tier3"), LootTable.lootTable()
                .withPool(pool(1,
                        stack(Items.COOKED_BEEF, 5, 2, 4),
                        stack(Items.SPECTRAL_ARROW, 3, 4, 8),
                        stack(Items.WIND_CHARGE, 2, 2, 4),
                        potion(Potions.STRONG_HEALING, 3),
                        item(Items.GOLDEN_APPLE, 2))));
    }

    private static LootPool.Builder key(float chance) {
        return pool(1, item(ModItems.DUNGEON_KEY, 1))
                .when(LootItemRandomChanceCondition.randomChance(chance));
    }
}