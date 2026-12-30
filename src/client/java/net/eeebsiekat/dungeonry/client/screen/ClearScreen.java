package net.eeebsiekat.dungeonry.client.screen;

import net.eeebsiekat.dungeonry.client.hud.DungeonMapHud;
import net.eeebsiekat.dungeonry.network.LeaveDungeonPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.level.Levels;
import net.eeebsiekat.dungeonry.network.ClearPayload;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class ClearScreen extends Screen {
    private static final int PANEL_WIDTH = 200;
    private static final int PANEL_HEIGHT = 220;
    private static final int BAR_WIDTH = 120;
    private static final int BAR_HEIGHT = 10;
    private static final int CARD = 16;

    private static final int ROWS = 5;
    private int scroll;

    private static final Identifier BACKGROUND = Dungeonry.id("textures/gui/clear/background.png");
    private static final Identifier BAR_EMPTY = Dungeonry.id("textures/gui/clear/bar_empty.png");
    private static final Identifier BAR_FULL = Dungeonry.id("textures/gui/clear/bar_full.png");

    private static final String[] CARDS = {
            "joker", "ace", "2", "3", "4", "5", "6", "7", "8", "9", "10",
            "jack", "queen", "king", "knight", "warrior", "wizard"
    };

    private final ClearPayload result;

    public ClearScreen(ClearPayload result) {
        super(Component.literal("Cleared"));
        this.result = result;
    }

    @Override
    protected void init() {
        int y = panelTop() + 194;

        if (DungeonMapHud.map.rooms().isEmpty()) {
            addRenderableWidget(Button.builder(Component.literal("Continue"), pressed -> onClose())
                    .bounds(width / 2 - 50, y, 100, 20)
                    .build());
            return;
        }

        addRenderableWidget(Button.builder(Component.literal("Keep Looting"), pressed -> onClose())
                .bounds(width / 2 - 90, y, 88, 20)
                .build());
        addRenderableWidget(Button.builder(Component.literal("Ready to Leave"), pressed -> {
                    ClientPlayNetworking.send(LeaveDungeonPayload.INSTANCE);
                    onClose();
                })
                .bounds(width / 2 + 2, y, 88, 20)
                .build());
    }

    private int panelTop() {
        return height / 2 - PANEL_HEIGHT / 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int middle = width / 2;
        int left = middle - PANEL_WIDTH / 2;
        int top = panelTop();

        if (exists(BACKGROUND)) {
            image(graphics, BACKGROUND, left, top, PANEL_WIDTH, PANEL_WIDTH, PANEL_HEIGHT);
        } else {
            graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xC0000000);
        }

        super.extractRenderState(graphics);

        centered(graphics, "CLEARED", middle, top + 8, 0xFF55FF55);

        int titleWidth = font.width(result.dungeon()) + 4 + CARD;
        int titleLeft = middle - titleWidth / 2;
        graphics.text(font, result.dungeon(), titleLeft, top + 24, 0xFFFFFFFF, true);
        card(graphics, result.doorLevel(), titleLeft + titleWidth - CARD, top + 20);

        boolean max = result.level() >= Levels.MAX;
        float progress = max ? 1.0F : result.xp() / (float) Levels.xpToNext(result.level());
        int barLeft = middle - BAR_WIDTH / 2;
        int barTop = top + 48;
        int filled = (int) (BAR_WIDTH * progress);

        if (exists(BAR_EMPTY)) {
            image(graphics, BAR_EMPTY, barLeft, barTop, BAR_WIDTH, BAR_WIDTH, BAR_HEIGHT);
        } else {
            graphics.fill(barLeft, barTop, barLeft + BAR_WIDTH, barTop + BAR_HEIGHT, 0xFF404040);
        }

        if (exists(BAR_FULL)) {
            image(graphics, BAR_FULL, barLeft, barTop, filled, BAR_WIDTH, BAR_HEIGHT);
        } else {
            graphics.fill(barLeft, barTop, barLeft + filled, barTop + BAR_HEIGHT, 0xFFFFAA00);
        }

        card(graphics, result.level(), barLeft - CARD - 6, barTop - 3);

        if (!max) {
            card(graphics, result.level() + 1, barLeft + BAR_WIDTH + 6, barTop - 3);
        }

        String percent = max ? "MAX" : (int) (progress * 100) + "%";
        centered(graphics, percent + " (+ " + result.gained() + " xp)", middle, top + 64, 0xFFFFFFFF);

        centered(graphics, "LOOT:", middle, top + 80, 0xFFFFFF55);

        if (result.loot().isEmpty()) {
            centered(graphics, result.downed() ? "None, you went down" : "None", middle, top + 96, 0xFFAAAAAA);
            return;
        }

        int end = Math.min(result.loot().size(), scroll + ROWS);

        for (int i = scroll; i < end; i++) {
            ItemStack stack = result.loot().get(i);
            Component name = describe(stack);
            int y = top + 92 + (i - scroll) * 18;
            int rowLeft = middle - (CARD + 6 + font.width(name)) / 2;

            graphics.item(stack, rowLeft, y);
            graphics.text(font, name, rowLeft + CARD + 6, y + 4, 0xFFFFFFFF, true);
        }

        if (scroll > 0) {
            centered(graphics, "▲", middle + 88, top + 96, 0xFFFFFF55);
        }

        if (end < result.loot().size()) {
            centered(graphics, "▼", middle + 88, top + 168, 0xFFFFFF55);
        }
    }

    private static Component describe(ItemStack stack) {
        MutableComponent name = stack.getHoverName().copy();
        ItemEnchantments stored = stack.get(DataComponents.STORED_ENCHANTMENTS);

        if (stored != null && !stored.isEmpty()) {
            var first = stored.entrySet().iterator().next();
            name = Enchantment.getFullname(first.getKey(), first.getIntValue()).copy();
            name = Component.literal("Book: ").append(name);
        }

        if (stack.getCount() > 1) {
            name.append(" x" + stack.getCount());
        }

        return name;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, result.loot().size() - ROWS));
        return true;
    }

    private boolean exists(Identifier texture) {
        return minecraft.getResourceManager().getResource(texture).isPresent();
    }

    private void image(GuiGraphicsExtractor graphics, Identifier texture, int x, int y,
                       int width, int textureWidth, int textureHeight) {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, width, textureHeight,
                textureWidth, textureHeight);
    }

    private void card(GuiGraphicsExtractor graphics, int level, int x, int y) {
        String card = CARDS[Math.clamp(level, Levels.MIN, Levels.MAX) - 1];
        image(graphics, Dungeonry.id("textures/font/cards/" + card + ".png"), x, y, CARD, CARD, CARD);
    }

    private void centered(GuiGraphicsExtractor graphics, String text, int x, int y, int color) {
        graphics.text(font, text, x - font.width(text) / 2, y, color, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}