package net.eeebsiekat.dungeonry.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetPotionFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableSubProvider;

import net.eeebsiekat.dungeonry.Dungeonry;

abstract class DungeonLootProvider extends SimpleFabricLootTableSubProvider {
    private final CompletableFuture<HolderLookup.Provider> registries;

    DungeonLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                        ContextKeySet paramSet) {
        super(output, registries, paramSet);
        this.registries = registries;
    }

    protected static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, Dungeonry.id(path));
    }

    protected static Holder<ContextIntProvider> exactly(int number) {
        return ContextIntProviders.exactly(number);
    }

    protected static Holder<ContextIntProvider> range(int min, int max) {
        return ContextIntProviders.between(min, max);
    }

    protected static LootPool.Builder pool(int rolls, UniformContainerBase.Builder<?>... entries) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(exactly(rolls));

        for (UniformContainerBase.Builder<?> entry : entries) {
            pool.add(entry);
        }

        return pool;
    }

    protected static UniformContainerBase.Builder<?> item(ItemLike item, int weight) {
        return LootItem.lootTableItem(item).setWeight(weight);
    }

    protected static UniformContainerBase.Builder<?> stack(ItemLike item, int weight, int min, int max) {
        return LootItem.lootTableItem(item).setWeight(weight)
                .apply(SetItemCountFunction.setCount(range(min, max)));
    }

    protected UniformContainerBase.Builder<?> enchanted(ItemLike item, int weight, int levels) {
        return LootItem.lootTableItem(item).setWeight(weight)
                .apply(EnchantWithLevelsFunction.enchantWithLevels(
                        registries.join().lookupOrThrow(Registries.ENCHANTMENT), exactly(levels)));
    }

    protected static UniformContainerBase.Builder<?> potion(Holder<Potion> potion, int weight) {
        return potion(Items.POTION, potion, weight);
    }

    protected static UniformContainerBase.Builder<?> potion(Item bottle, Holder<Potion> potion, int weight) {
        return LootItem.lootTableItem(bottle).setWeight(weight)
                .apply(SetPotionFunction.setPotion(potion));
    }
}