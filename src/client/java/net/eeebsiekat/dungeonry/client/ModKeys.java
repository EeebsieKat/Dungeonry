package net.eeebsiekat.dungeonry.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.eeebsiekat.dungeonry.client.hud.DungeonMapOverlay;
import net.eeebsiekat.dungeonry.client.screen.LevelScreen;
import net.minecraft.client.KeyMapping;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.client.hud.DungeonMapHud;

public final class ModKeys {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Dungeonry.id("main"));

    private static final KeyMapping EXPAND_MAP = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.dungeonry.expand_map", InputConstants.Type.KEYBOARD, InputConstants.KEY_V, CATEGORY));

    private static final KeyMapping WORLD_MAP = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.dungeonry.world_map", InputConstants.Type.KEYBOARD, InputConstants.KEY_C, CATEGORY));

    private static final KeyMapping LEVEL_SCREEN = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.dungeonry.level_screen", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, CATEGORY));

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (EXPAND_MAP.consumeClick()) {
                DungeonMapHud.expanded = !DungeonMapHud.expanded;
            }
            while (WORLD_MAP.consumeClick()) {
                DungeonMapOverlay.enabled = !DungeonMapOverlay.enabled;
            }
            while (LEVEL_SCREEN.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new LevelScreen());
                }
            }
        });
    }
}