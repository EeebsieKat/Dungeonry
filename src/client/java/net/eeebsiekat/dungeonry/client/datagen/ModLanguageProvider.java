package net.eeebsiekat.dungeonry.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;

import net.eeebsiekat.dungeonry.block.ModBlocks;
import net.eeebsiekat.dungeonry.entity.ModEntities;
import net.eeebsiekat.dungeonry.item.ModItems;

public class ModLanguageProvider extends FabricLanguageProvider {
    public ModLanguageProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder translations) {
        translations.add(ModBlocks.BOUNTY_BOARD, "Bounty Board");
        translations.add(ModBlocks.DUNGEON_DOOR, "Dungeon Door");
        translations.add(ModBlocks.WEAPON_RACK, "Weapon Rack");
        translations.add(ModBlocks.LOOT_CHEST_TIER1, "Loot Chest [T1]");
        translations.add(ModBlocks.LOOT_CHEST_TIER2, "Loot Chest [T2]");
        translations.add(ModBlocks.LOOT_CHEST_TIER3, "Loot Chest [T3]");
        translations.add(ModItems.CHEST_SICKLE, "Chest Sickle");
        translations.add(ModItems.WINTERHORN_SPEAR, "Winterhorn Spear");
        translations.add(ModItems.SWORDBOARD, "Swordboard");
        translations.add(ModItems.DUNGEON_KEY, "Dungeon Key");
        translations.add(ModItems.PRACTICE_DUMMY, "Practice Dummy");
        translations.add(ModEntities.PRACTICE_DUMMY, "Practice Dummy");
        translations.add("enchantment.dungeonry.skyward", "Skyward");

        //Deco
        translations.add(ModBlocks.SHIPS_WHEEL, "Ship's Wheel");
        translations.add(ModBlocks.SHIPS_WHEEL_CHANDELIER, "Ship's Wheel Chandelier");
        translations.add(ModBlocks.LANTERN_CHANDELIER, "Lantern Chandelier");
        translations.add(ModBlocks.DECO_POT, "Decorative Pot");
        translations.add(ModBlocks.DUNGEON_LANTERN, "Dungeon Lantern");
        translations.add(ModBlocks.DUNGEON_SOUL_LANTERN, "Dungeon Soul Lantern");
        translations.add(ModBlocks.IRON_GRATE, "Iron Grate");

        //Utility
        translations.add("key.dungeonry.expand_map", "Expand Dungeon Map");
        translations.add("key.dungeonry.world_map", "Toggle World Map");
        translations.add("key.dungeonry.level_screen", "View Level Progress");
        translations.add("key.category.dungeonry.main", "Dungeonry");

        translations.add("gamerule.dungeonry.only_adventure_mode_quests", "Only Adventure Mode Quests");
    }
}