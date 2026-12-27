package net.eeebsiekat.dungeonry.badge;

import java.util.List;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.level.Levels;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import net.eeebsiekat.badgelib.Badge;
import net.eeebsiekat.badgelib.BadgeApi;

public final class DungeonBadges {
    public static final List<String> ICONS = List.of("star", "check", "hammer", "heart", "crown");

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, name);
    }

    public static void register() {
        Identifier font = id("badges");

        for (int i = 0; i < ICONS.size(); i++) {
            BadgeApi.registerIcon(id(ICONS.get(i)), font, (char) ('\uE000' + i));
        }

        for (int level = Levels.MIN; level <= Levels.MAX; level++) {
            BadgeApi.registerIcon(id("level_" + level), font, (char) ('\uE100' + level - 1));
        }

        BadgeApi.addLeading(entity -> {
            if (!(entity instanceof Player) && !entity.hasAttached(Levels.LEVEL)) {
                return null;
            }

            int level = Levels.get(entity);
            return new Badge(id("level_" + level), Levels.color(level));
        });
    }
}