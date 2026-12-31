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
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
            entries.accept(ModItems.SHIPS_WHEEL);
            entries.accept(ModItems.SHIPS_WHEEL_CHANDELIER);
            entries.accept(ModItems.LANTERN_CHANDELIER);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(ModItems.DUNGEON_KEY);
        });
    }
}