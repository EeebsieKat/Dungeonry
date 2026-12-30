package net.eeebsiekat.dungeonry.client.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

public class ModRewardLootProvider extends DungeonLootProvider {
    public ModRewardLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, LootContextParamSets.GIFT);
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(key("dungeon/tier1"), LootTable.lootTable()
                .withPool(pool(1,
                        enchanted(Items.IRON_SWORD, 1, 10),
                        enchanted(Items.IRON_HELMET, 1, 10),
                        enchanted(Items.IRON_BOOTS, 1, 10),
                        item(Items.SHIELD, 1)))
                .withPool(pool(2,
                        stack(Items.IRON_INGOT, 3, 2, 5),
                        stack(Items.COPPER_INGOT, 3, 3, 8),
                        stack(Items.LAPIS_LAZULI, 2, 3, 8)))
                .withPool(pool(1,
                        stack(Items.BREAD, 1, 3, 6),
                        stack(Items.COOKED_COD, 1, 3, 6)))
                .withPool(pool(1,
                        potion(Potions.HEALING, 1),
                        potion(Potions.WATER_BREATHING, 1)))
                .withPool(pool(1,
                        enchanted(Items.BOOK, 1, 8),
                        EmptyLootItem.emptyItem().setWeight(2))));

        output.accept(key("dungeon/tier2"), LootTable.lootTable()
                .withPool(pool(1,
                        enchanted(Items.DIAMOND_SWORD, 1, 18),
                        enchanted(Items.DIAMOND_BOOTS, 1, 18),
                        enchanted(Items.IRON_CHESTPLATE, 1, 20),
                        enchanted(Items.CROSSBOW, 1, 18)))
                .withPool(pool(2,
                        stack(Items.IRON_INGOT, 3, 5, 10),
                        stack(Items.GOLD_INGOT, 3, 3, 8),
                        stack(Items.DIAMOND, 2, 1, 3)))
                .withPool(pool(1,
                        stack(Items.COOKED_BEEF, 1, 4, 10),
                        stack(Items.GOLDEN_APPLE, 1, 2, 2)))
                .withPool(pool(1,
                        potion(Potions.STRONG_HEALING, 1),
                        potion(Potions.STRENGTH, 1),
                        potion(Potions.SWIFTNESS, 1)))
                .withPool(pool(1,
                        enchanted(Items.BOOK, 1, 20))));

        output.accept(key("dungeon/tier3"), LootTable.lootTable()
                .withPool(pool(2,
                        enchanted(Items.DIAMOND_HELMET, 2, 30),
                        enchanted(Items.DIAMOND_CHESTPLATE, 2, 30),
                        enchanted(Items.DIAMOND_LEGGINGS, 2, 30),
                        enchanted(Items.DIAMOND_BOOTS, 2, 30),
                        item(Items.NETHERITE_SCRAP, 1)))
                .withPool(pool(3,
                        stack(Items.DIAMOND, 3, 3, 8),
                        stack(Items.EMERALD, 3, 6, 16),
                        stack(Items.GOLD_INGOT, 3, 8, 16),
                        item(Items.NETHERITE_INGOT, 1)))
                .withPool(pool(1,
                        stack(Items.GOLDEN_CARROT, 4, 8, 16),
                        item(Items.ENCHANTED_GOLDEN_APPLE, 1)))
                .withPool(pool(2,
                        enchanted(Items.BOOK, 1, 30)))
                .withPool(pool(2,
                        potion(Potions.STRONG_HEALING, 1),
                        potion(Potions.STRONG_STRENGTH, 1),
                        potion(Potions.STRONG_REGENERATION, 1),
                        potion(Potions.LONG_FIRE_RESISTANCE, 1))));
    }
}