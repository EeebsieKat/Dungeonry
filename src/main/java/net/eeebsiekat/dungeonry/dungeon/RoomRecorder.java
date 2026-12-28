package net.eeebsiekat.dungeonry.dungeon;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class RoomRecorder {
    private static ServerLevel target;
    private static List<BoundingBox> boxes;

    static void start(ServerLevel level) {
        target = level;
        boxes = new ArrayList<>();
    }

    static List<BoundingBox> stop() {
        List<BoundingBox> result = boxes;
        target = null;
        boxes = null;
        return result;
    }

    public static void record(ServerLevelAccessor level, BoundingBox box, BoundingBox clip) {
        if (target == null || level != target) {
            return;
        }

        if (clip != null) {
            box = new BoundingBox(
                    Math.max(box.minX(), clip.minX()), Math.max(box.minY(), clip.minY()),
                    Math.max(box.minZ(), clip.minZ()), Math.min(box.maxX(), clip.maxX()),
                    Math.min(box.maxY(), clip.maxY()), Math.min(box.maxZ(), clip.maxZ()));
        }

        boxes.add(box);
    }
}