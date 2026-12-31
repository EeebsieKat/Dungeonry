package net.eeebsiekat.dungeonry.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import net.eeebsiekat.dungeonry.level.Levels;

public class LevelScreen extends Screen {
    private static final int PANEL_WIDTH = 200;
    private static final int PANEL_HEIGHT = 110;

    public LevelScreen() {
        super(Component.literal("Your Level"));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Close"), pressed -> onClose())
                .bounds(width / 2 - 50, height / 2 + 28, 100, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        if (minecraft.player == null) {
            return;
        }

        int middle = width / 2;
        int left = middle - PANEL_WIDTH / 2;
        int top = height / 2 - PANEL_HEIGHT / 2;

        // graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xC0000000);
        super.extractRenderState(graphics);

        int level = Levels.get(minecraft.player);
        int xp = Levels.getXp(minecraft.player);
        String progress = level >= Levels.MAX ? "MAX"
                : xp + " / " + Levels.xpToNext(level) + " xp ("
                + (int) (LevelBar.progress(level, xp) * 100) + "%)";

        centered(graphics, "YOUR LEVEL", middle, top + 10, 0xFFFFFF55);
        LevelBar.draw(graphics, level, xp, middle, top + 34);
        centered(graphics, progress, middle, top + 54, 0xFFFFFFFF);
    }

    private void centered(GuiGraphicsExtractor graphics, String text, int x, int y, int color) {
        graphics.text(font, text, x - font.width(text) / 2, y, color, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}