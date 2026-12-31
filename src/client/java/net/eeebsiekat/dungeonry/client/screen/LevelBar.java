package net.eeebsiekat.dungeonry.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.level.Levels;

final class LevelBar {
    private static final int WIDTH = 120;
    private static final int HEIGHT = 10;
    static final int CARD = 16;

    private static final Identifier EMPTY = Dungeonry.id("textures/gui/clear/bar_empty.png");
    private static final Identifier FULL = Dungeonry.id("textures/gui/clear/bar_full.png");

    private static final String[] CARDS = {
            "joker", "ace", "2", "3", "4", "5", "6", "7", "8", "9", "10",
            "jack", "queen", "king", "knight", "warrior", "wizard"
    };

    static void draw(GuiGraphicsExtractor graphics, int level, int xp, int middle, int top) {
        boolean max = level >= Levels.MAX;
        float progress = progress(level, xp);
        int left = middle - WIDTH / 2;
        int filled = (int) (WIDTH * progress);

        if (exists(EMPTY)) {
            image(graphics, EMPTY, left, top, WIDTH, WIDTH, HEIGHT);
        } else {
            graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xFF404040);
        }

        if (exists(FULL)) {
            image(graphics, FULL, left, top, filled, WIDTH, HEIGHT);
        } else {
            graphics.fill(left, top, left + filled, top + HEIGHT, 0xFFFFAA00);
        }

        card(graphics, level, left - CARD - 6, top - 3);

        if (!max) {
            card(graphics, level + 1, left + WIDTH + 6, top - 3);
        }
    }

    static float progress(int level, int xp) {
        return level >= Levels.MAX ? 1.0F : xp / (float) Levels.xpToNext(level);
    }

    static void card(GuiGraphicsExtractor graphics, int level, int x, int y) {
        String card = CARDS[Math.clamp(level, Levels.MIN, Levels.MAX) - 1];
        image(graphics, Dungeonry.id("textures/font/cards/" + card + ".png"), x, y, CARD, CARD, CARD);
    }

    static boolean exists(Identifier texture) {
        return Minecraft.getInstance().getResourceManager().getResource(texture).isPresent();
    }

    static void image(GuiGraphicsExtractor graphics, Identifier texture, int x, int y,
                      int width, int textureWidth, int textureHeight) {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, width, textureHeight,
                textureWidth, textureHeight);
    }
}