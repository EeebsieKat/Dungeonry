package net.eeebsiekat.dungeonry.tab;

import net.eeebsiekat.dungeonry.block.ModBlocks;
import net.minecraft.world.item.CreativeModeTabs;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.eeebsiekat.dungeonry.item.ModItems;

public final class ModCreativeModeTabs {
    public static void register() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(ModItems.WINTERHORN_SPEAR);
            entries.accept(ModItems.PRACTICE_DUMMY);
            entries.accept(ModItems.SWORDBOARD);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
            entries.accept(ModItems.BOUNTY_BOARD);
            entries.accept(ModItems.WEAPON_RACK);
            entries.accept(ModItems.LOOT_CHEST_TIER1);
            entries.accept(ModItems.LOOT_CHEST_TIER2);
            entries.accept(ModItems.LOOT_CHEST_TIER3);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
            entries.accept(ModItems.SHIPS_WHEEL);
            entries.accept(ModItems.SHIPS_WHEEL_CHANDELIER);
            entries.accept(ModItems.LANTERN_CHANDELIER);
            entries.accept(ModItems.DECO_POT);
            entries.accept(ModItems.DUNGEON_LANTERN);
            entries.accept(ModItems.DUNGEON_SOUL_LANTERN);
            entries.accept(ModItems.IRON_GRATE);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(ModItems.DUNGEON_KEY);
            entries.accept(ModItems.CHEST_SICKLE);
        });
    }
}