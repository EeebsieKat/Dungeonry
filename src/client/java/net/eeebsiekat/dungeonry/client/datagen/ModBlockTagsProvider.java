package net.eeebsiekat.dungeonry.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;

import net.eeebsiekat.dungeonry.block.ModBlocks;

public class ModBlockTagsProvider extends FabricTagsProvider.BlockTagsProvider {
    public ModBlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(BlockTags.MINEABLE_WITH_AXE)
                .add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.BOUNTY_BOARD).orElseThrow())
                .add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.WEAPON_RACK).orElseThrow());
        builder(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(BuiltInRegistries.BLOCK.getResourceKey(ModBlocks.IRON_GRATE).orElseThrow());
    }
}