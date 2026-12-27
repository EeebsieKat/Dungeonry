package net.eeebsiekat.dungeonry.client.screen;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.eeebsiekat.dungeonry.level.Levels;
import net.eeebsiekat.dungeonry.network.LobbyActionPayload;
import net.eeebsiekat.dungeonry.network.LobbyPayload;

public class LobbyScreen extends Screen {
    private static final EquipmentSlot[] SHOWN = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };

    private static final class Dummy extends RemotePlayer {
        private static int nextId = -1000;

        Dummy(ClientLevel level, GameProfile profile) {
            super(level, profile);
            setId(nextId--);
            getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7F); // Show all skin layers
        }
    }

    private final Map<UUID, Dummy> dummies = new HashMap<>();
    private LobbyPayload lobby;
    private boolean closedByServer;

    private LobbyScreen(LobbyPayload lobby) {
        super(Component.literal(lobby.dungeon()));
        update(lobby);
    }

    public static void receive(Minecraft client, LobbyPayload payload) {
        if (client.gui.screen() instanceof LobbyScreen screen) {
            if (payload.members().isEmpty()) {
                screen.closedByServer = true;
                client.gui.setScreen(null);
            } else {
                boolean rebuild = screen.lobby.canStart() != payload.canStart();
                screen.update(payload);

                if (rebuild) {
                    screen.rebuildWidgets();
                }
            }
        } else if (!payload.members().isEmpty()) {
            client.gui.setScreen(new LobbyScreen(payload));
        }
    }

    private void update(LobbyPayload payload) {
        lobby = payload;
        Minecraft client = Minecraft.getInstance();

        for (LobbyPayload.Member member : payload.members()) {
            PlayerInfo info = client.getConnection().getPlayerInfo(member.id());

            if (info == null) {
                continue;
            }

            Dummy dummy = dummies.computeIfAbsent(member.id(), id -> new Dummy(client.level, info.getProfile()));

            for (int i = 0; i < SHOWN.length; i++) {
                dummy.setItemSlot(SHOWN[i], member.equipment().get(i));
            }
        }
    }

    @Override
    protected void init() {
        int y = height / 2 + 82;
        Button start = Button.builder(Component.literal("Start"),
                        pressed -> ClientPlayNetworking.send(new LobbyActionPayload(true)))
                .bounds(width / 2 - 104, y, 100, 20)
                .build();
        start.active = lobby.canStart();
        addRenderableWidget(start);

        addRenderableWidget(Button.builder(Component.literal("Leave"), pressed -> onClose())
                .bounds(width / 2 + 4, y, 100, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        centered(graphics, lobby.dungeon() + " (requires " + Levels.cardName(lobby.requiredLevel()) + ")",
                width / 2, height / 2 - 100, 0xFFFFFFFF);
        centered(graphics, "Leader: " + lobby.leader(), width / 2, height / 2 - 88, 0xFFAAAAAA);

        int slot = Math.min(84, (width - 8) / 4);
        int left = width / 2 - slot * lobby.members().size() / 2;
        int top = height / 2 - 72;

        for (LobbyPayload.Member member : lobby.members()) {
            graphics.fill(left + 2, top, left + slot - 2, top + 148, 0x80000000);
            Dummy dummy = dummies.get(member.id());

            if (dummy != null) {
                EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics,
                        left + 2, top + 2, left + slot - 2, top + 112, 42.0F, 0.0625F, dummy);
            }

            int middle = left + slot / 2;
            centered(graphics, font.plainSubstrByWidth(member.name(), slot - 6), middle, top + 114, 0xFFFFFFFF);
            centered(graphics, Levels.cardName(member.level()), middle, top + 124, 0xFFFFAA00);

            boolean fine = member.problem().isEmpty();
            String status = !fine ? member.problem() : member.joined() ? "Ready" : "Not here";
            centered(graphics, status, middle, top + 136,
                    !fine ? 0xFFFF5555 : member.joined() ? 0xFF55FF55 : 0xFF888888);
            left += slot;
        }
    }

    private void centered(GuiGraphicsExtractor graphics, String text, int x, int y, int color) {
        graphics.text(font, text, x - font.width(text) / 2, y, color, true);
    }

    @Override
    public void removed() {
        if (!closedByServer) {
            ClientPlayNetworking.send(new LobbyActionPayload(false));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}