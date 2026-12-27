package net.eeebsiekat.dungeonry.client.hud;

import java.util.List;

import net.eeebsiekat.badgelib.client.BadgeText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

import net.eeebsiekat.dungeonry.network.PartyPayload;

public final class PartyHud {
    public static List<PartyPayload.Member> members = List.of();

    public static void extract(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();

        if (client.getConnection() == null) {
            return;
        }

        Font font = client.font;
        int x = 4;
        int y = 4;

        for (PartyPayload.Member member : members) {
            PlayerInfo info = client.getConnection().getPlayerInfo(member.id());

            if (info != null) {
                PlayerFaceExtractor.extractRenderState(graphics, info.getSkin(), x, y, 16);
            }

            graphics.text(font, member.name(), x + 20, y, 0xFFFFFFFF, true);
            Component badges = BadgeText.build(member.badges());

            if (badges != null) {
                graphics.text(font, badges, x + 24 + font.width(member.name()), y, 0xFFFFFFFF, true);
            }

            float fraction = Math.clamp(member.health() / member.maxHealth(), 0.0F, 1.0F);
            graphics.fill(x + 20, y + 10, x + 100, y + 15, 0xFF3A0000);
            graphics.fill(x + 20, y + 10, x + 20 + (int) (80 * fraction), y + 15, 0xFFE03030);
            graphics.text(font, String.valueOf((int) Math.ceil(member.health())), x + 104, y + 9, 0xFFFFFFFF, true);

            int itemX = x;

            for (ItemStack stack : member.armor()) {
                graphics.item(stack, itemX, y + 18);
                graphics.itemDecorations(font, stack, itemX, y + 18);
                itemX += 18;
            }

            int effectX = x;

            for (MobEffectInstance effect : member.effects()) {
                graphics.blitSprite(GuiPipeline.TEXTURED, Hud.getMobEffectSprite(effect.getEffect()),
                        effectX, y + 36, 12, 12);
                effectX += 14;
            }

            y += 54;
        }
    }
}