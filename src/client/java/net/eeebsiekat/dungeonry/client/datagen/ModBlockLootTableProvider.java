package net.eeebsiekat.dungeonry.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;

import net.eeebsiekat.dungeonry.block.ModBlocks;

public class ModBlockLootTableProvider extends FabricBlockLootSubProvider {
    public ModBlockLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        dropSelf(ModBlocks.BOUNTY_BOARD);
        dropSelf(ModBlocks.WEAPON_RACK);
        dropSelf(ModBlocks.DUNGEON_LANTERN);
        dropSelf(ModBlocks.DUNGEON_SOUL_LANTERN);
        dropSelf(ModBlocks.IRON_GRATE);
        dropSelf(ModBlocks.SHIPS_WHEEL_CHANDELIER);
        dropSelf(ModBlocks.LANTERN_CHANDELIER);
        dropSelf(ModBlocks.SHIPS_WHEEL);
    }
}