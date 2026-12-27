package net.eeebsiekat.dungeonry.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.eeebsiekat.dungeonry.network.BoardActionPayload;
import net.eeebsiekat.dungeonry.network.BoardPayload;
import net.eeebsiekat.dungeonry.level.Levels;

public class BoardScreen extends Screen {
    private static final int INK = 0xFF3A2410;

    private final BoardPayload board;
    private final long openedAt = System.currentTimeMillis();

    public BoardScreen(BoardPayload board) {
        super(Component.literal("Bounty Board"));
        this.board = board;
    }

    @Override
    protected void init() {
        int y = height / 2 - 40;

        for (BoardPayload.Offer offer : board.offers()) {
            String label = switch (offer.status()) {
                case BoardPayload.ACTIVE -> "Abandon";
                case BoardPayload.COMPLETE -> "Turn in";
                case BoardPayload.COOLDOWN -> "Wait";
                case BoardPayload.LOCKED -> "Locked";
                default -> "Claim";
            };

            Button button = Button.builder(Component.literal(label), pressed -> send(offer))
                    .bounds(width / 2 + 68, y + 4, 62, 20)
                    .build();
            button.active = offer.status() != BoardPayload.COOLDOWN && offer.status() != BoardPayload.LOCKED;
            addRenderableWidget(button);
            y += 44;
        }
    }

    private void send(BoardPayload.Offer offer) {
        ClientPlayNetworking.send(new BoardActionPayload(board.pos(), offer.id(),
                offer.status() == BoardPayload.ACTIVE));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        graphics.fill(width / 2 - 143, height / 2 - 75, width / 2 + 143, height / 2 + 97, 0xFF5A3A1E);
        graphics.fill(width / 2 - 140, height / 2 - 72, width / 2 + 140, height / 2 + 94, 0xFFE8D5A8);
        super.extractRenderState(graphics);

        centered(graphics, "Bounty Board", height / 2 - 65);
        String progress = board.xpNeeded() == 0 ? "Max level" : board.xp() + "/" + board.xpNeeded() + " XP";
        centered(graphics, "Card " + Levels.cardName(board.level()) + " - " + progress, height / 2 - 53);

        if (board.offers().isEmpty()) {
            centered(graphics, "No bounties for your level", height / 2);
        }

        int x = width / 2 - 130;
        int y = height / 2 - 40;

        for (BoardPayload.Offer offer : board.offers()) {
            graphics.text(font, offer.name(), x, y, INK, false);
            graphics.text(font, font.plainSubstrByWidth(offer.description(), 192), x, y + 11, 0xFF6B4A2B, false);
            graphics.text(font, details(offer), x, y + 22, INK, false);
            y += 44;
        }
    }

    private String details(BoardPayload.Offer offer) {
        long elapsed = (System.currentTimeMillis() - openedAt) / 1000;
        long seconds = Math.max(0, offer.seconds() - elapsed);
        String xp = offer.minXp() == offer.maxXp() ? offer.minXp() + " XP" : offer.minXp() + "-" + offer.maxXp() + " XP";
        String time = offer.seconds() == 0 ? "" : "  " + (seconds / 60) + "m " + (seconds % 60) + "s";

        return switch (offer.status()) {
            case BoardPayload.ACTIVE, BoardPayload.COMPLETE ->
                    offer.progress() + "/" + offer.goal() + "  " + xp + time;
            case BoardPayload.COOLDOWN -> "Available in" + time;
            default -> xp + time;
        };
    }

    private void centered(GuiGraphicsExtractor graphics, String text, int y) {
        graphics.text(font, text, width / 2 - font.width(text) / 2, y, INK, false);
    }
}