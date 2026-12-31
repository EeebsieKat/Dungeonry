package net.eeebsiekat.dungeonry.client.hud;

import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.eeebsiekat.dungeonry.network.MapPayload;

public final class DungeonMapHud {
    public static boolean expanded;
    private static final float SCALE = 1.25F;

    public static MapPayload map = MapPayload.EMPTY;

    public static void extract(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();

        if (DungeonMapOverlay.enabled || map.rooms().isEmpty() || client.player == null) {
            return;
        }

        int size = expanded ? 130 : 70;
        int left = graphics.guiWidth() - size - 4;
        int top = graphics.guiHeight() - size - 4;
        int centerX = left + size / 2;
        int centerZ = top + size / 2;
        double playerX = client.player.getX();
        double playerZ = client.player.getZ();

        for (MapPayload.Room room : map.rooms()) {
            int x1 = centerX + (int) Math.round((room.x() - playerX) * SCALE);
            int z1 = centerZ + (int) Math.round((room.z() - playerZ) * SCALE);
            int x2 = centerX + (int) Math.round((room.x() + room.width() - playerX) * SCALE);
            int z2 = centerZ + (int) Math.round((room.z() + room.depth() - playerZ) * SCALE);

            if (room.width() > 2 && room.depth() > 2) {
                x2--;
                z2--;
            } else {
                x2 = Math.max(x2, x1 + 1);
                z2 = Math.max(z2, z1 + 1);
            }

            x1 = Math.max(x1, left);
            z1 = Math.max(z1, top);
            x2 = Math.min(x2, left + size);
            z2 = Math.min(z2, top + size);

            if (x1 < x2 && z1 < z2) {
                graphics.fill(x1, z1, x2, z2, room.pending() ? 0xFFD02020 : 0xFFFFFFFF);
            }
        }

        for (MapPayload.Dot dot : map.dots()) {
            boolean self = dot.id().equals(client.player.getUUID());
            int x = self ? centerX : centerX + (int) Math.round((dot.x() - playerX) * SCALE);
            int z = self ? centerZ : centerZ + (int) Math.round((dot.z() - playerZ) * SCALE);
            int radius = self ? 2 : 1;

            if (x < left || x >= left + size || z < top || z >= top + size) {
                continue;
            }

            graphics.fill(x - radius - 1, z - radius - 1, x + radius + 1, z + radius + 1, 0xFF000000);
            graphics.fill(x - radius, z - radius, x + radius, z + radius, color(dot.id()));
        }
    }

    // Locator bar color!
    static int color(UUID id) {
        int hash = id.hashCode();
        int red = hash >> 16 & 0xFF;
        int green = hash >> 8 & 0xFF;
        int blue = hash & 0xFF;
        float scale = 0.9F * 255 / Math.max(1, Math.max(red, Math.max(green, blue)));

        return 0xFF000000 | (int) (red * scale) << 16 | (int) (green * scale) << 8 | (int) (blue * scale);
    }
}