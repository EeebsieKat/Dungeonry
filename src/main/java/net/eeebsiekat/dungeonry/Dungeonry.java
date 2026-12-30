package net.eeebsiekat.dungeonry;

import net.eeebsiekat.dungeonry.dungeon.ExoticWeapons;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.eeebsiekat.dungeonry.badge.BadgeCommand;
import net.eeebsiekat.dungeonry.badge.DungeonBadges;
import net.eeebsiekat.dungeonry.block.ModBlocks;
import net.eeebsiekat.dungeonry.block.entity.ModBlockEntities;
import net.eeebsiekat.dungeonry.bounty.Bounties;
import net.eeebsiekat.dungeonry.dungeon.DungeonLobby;
import net.eeebsiekat.dungeonry.dungeon.DungeonTypes;
import net.eeebsiekat.dungeonry.dungeon.Dungeons;
import net.eeebsiekat.dungeonry.enchantment.ModEnchantmentEffects;
import net.eeebsiekat.dungeonry.enchantment.SoftLanding;
import net.eeebsiekat.dungeonry.entity.ModEntities;
import net.eeebsiekat.dungeonry.item.ModItems;
import net.eeebsiekat.dungeonry.level.Levels;
import net.eeebsiekat.dungeonry.network.ModNetworking;
import net.eeebsiekat.dungeonry.party.Party;
import net.eeebsiekat.dungeonry.tab.ModCreativeModeTabs;

public class Dungeonry implements ModInitializer {
    public static final String MOD_ID = "dungeonry";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModBlockEntities.register();
        ModEntities.register();
        ModItems.register();
        ModEnchantmentEffects.register();
        ModNetworking.register();
        ModCreativeModeTabs.register();

        // Systems
        DungeonBadges.register();
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                BadgeCommand.register(dispatcher));
        Party.register();
        Levels.register();
        Bounties.register();
        SoftLanding.register();
        Dungeons.register();
        DungeonTypes.load();
        ExoticWeapons.load();
        DungeonLobby.register();
    }
}