package net.eeebsiekat.dungeonry.client.hud;

import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.eeebsiekat.dungeonry.network.MapPayload;

public final class DungeonMapHud {
    private static final int SIZE = 100;
    private static final int TOP = 54;

    public static MapPayload map = MapPayload.EMPTY;

    public static void extract(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();

        if (map.rooms().isEmpty() || client.player == null) {
            return;
        }

        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        for (MapPayload.Room room : map.rooms()) {
            minX = Math.min(minX, room.x());
            minZ = Math.min(minZ, room.z());
            maxX = Math.max(maxX, room.x() + room.width());
            maxZ = Math.max(maxZ, room.z() + room.depth());
        }

        float scale = Math.min(2.0F, (SIZE - 6) / (float) Math.max(1, Math.max(maxX - minX, maxZ - minZ)));
        int left = graphics.guiWidth() - SIZE - 4;
        int originX = left + (SIZE - Math.round((maxX - minX) * scale)) / 2;
        int originZ = TOP + (SIZE - Math.round((maxZ - minZ) * scale)) / 2;

        graphics.fill(left, TOP, left + SIZE, TOP + SIZE, 0xFF000000);

        for (MapPayload.Room room : map.rooms()) {
            int x1 = originX + Math.round((room.x() - minX) * scale);
            int z1 = originZ + Math.round((room.z() - minZ) * scale);
            int x2 = originX + Math.round((room.x() + room.width() - minX) * scale);
            int z2 = originZ + Math.round((room.z() + room.depth() - minZ) * scale);

            if (room.width() > 2 && room.depth() > 2) {
                x2--;
                z2--;
            }

            graphics.fill(x1, z1, Math.max(x2, x1 + 1), Math.max(z2, z1 + 1), 0xFFFFFFFF);

            if (room.pending()) {
                int x = (x1 + x2) / 2;
                int z = (z1 + z2) / 2;
                graphics.fill(x - 1, z - 1, x + 1, z + 1, 0xFFD02020);
            }
        }

        for (MapPayload.Dot dot : map.dots()) {
            int x = originX + Math.round((dot.x() - minX) * scale);
            int z = originZ + Math.round((dot.z() - minZ) * scale);
            int radius = dot.id().equals(client.player.getUUID()) ? 2 : 1;

            graphics.fill(x - radius - 1, z - radius - 1, x + radius + 1, z + radius + 1, 0xFF000000);
            graphics.fill(x - radius, z - radius, x + radius, z + radius, color(dot.id()));
        }
    }

    private static int color(UUID id) {
        int hash = id.hashCode();
        int red = hash >> 16 & 0xFF;
        int green = hash >> 8 & 0xFF;
        int blue = hash & 0xFF;
        float scale = 0.9F * 255 / Math.max(1, Math.max(red, Math.max(green, blue)));

        return 0xFF000000 | (int) (red * scale) << 16 | (int) (green * scale) << 8 | (int) (blue * scale);
    }
}