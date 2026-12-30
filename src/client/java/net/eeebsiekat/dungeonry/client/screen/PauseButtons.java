package net.eeebsiekat.dungeonry.client.screen;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;

import net.eeebsiekat.dungeonry.client.hud.DungeonMapHud;
import net.eeebsiekat.dungeonry.network.LeaveDungeonPayload;

public final class PauseButtons {
    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof PauseScreen) || DungeonMapHud.map.rooms().isEmpty()) {
                return;
            }

            int bottom = Screens.getWidgets(screen).stream()
                    .filter(widget -> widget instanceof Button)
                    .mapToInt(widget -> widget.getY() + widget.getHeight())
                    .max()
                    .orElse(0);

            if (bottom == 0) {
                return;
            }

            Button leave = Button.builder(Component.literal("Leave Dungeon"), pressed -> {
                        ClientPlayNetworking.send(LeaveDungeonPayload.INSTANCE);
                        client.gui.setScreen(null);
                    })
                    .bounds(width / 2 - 102, bottom + 4, 204, 20)
                    .build();

            if (!DungeonMapHud.map.canLeave()) {
                leave.active = false;
                leave.setTooltip(Tooltip.create(Component.literal("Only the party leader can leave")));
            }

            Screens.getWidgets(screen).add(leave);
        });
    }
}