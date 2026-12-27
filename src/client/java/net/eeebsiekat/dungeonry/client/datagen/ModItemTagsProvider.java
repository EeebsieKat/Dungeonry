package net.eeebsiekat.dungeonry.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;

import net.eeebsiekat.dungeonry.item.ModItems;
import net.eeebsiekat.dungeonry.tags.ModTags;

public class ModItemTagsProvider extends FabricTagsProvider.ItemTagsProvider {
    public ModItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        var spear = BuiltInRegistries.ITEM.getResourceKey(ModItems.WINTERHORN_SPEAR).orElseThrow();

        builder(ItemTags.SPEARS).add(spear);
        builder(ModTags.SKYWARD_ENCHANTABLE).add(spear);
    }
}