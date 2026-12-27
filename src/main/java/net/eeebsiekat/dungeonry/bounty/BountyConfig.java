package net.eeebsiekat.dungeonry.bounty;

import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.badge.DungeonBadges;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.Registry;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

import net.fabricmc.loader.api.FabricLoader;

public final class BountyConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(Dungeonry.MOD_ID);
    private static final Gson GSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create();

    private record Root(Integer rotationMinutes, List<Bounty> bounties) { }

    private static List<Bounty> bounties = List.of();
    private static int rotationMinutes = 30;

    public static List<Bounty> all() {
        return bounties;
    }

    public static int rotationMinutes() {
        return rotationMinutes;
    }

    public static Bounty byId(String id) {
        for (Bounty bounty : bounties) {
            if (bounty.id().equals(id)) {
                return bounty;
            }
        }

        return null;
    }

    public static boolean load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("dungeonry/bounties.json");

        try {
            if (Files.notExists(file)) {
                writeDefault(file);
            }

            Root root;

            try (Reader reader = Files.newBufferedReader(file)) {
                root = GSON.fromJson(reader, Root.class);
            }

            List<Bounty> loaded = new ArrayList<>();
            Set<String> ids = new HashSet<>();

            for (Bounty bounty : root.bounties()) {
                if (valid(bounty) && ids.add(bounty.id())) {
                    loaded.add(bounty);
                } else {
                    LOGGER.warn("Skipping invalid or duplicate bounty: {}", bounty);
                }
            }

            bounties = List.copyOf(loaded);
            rotationMinutes = root.rotationMinutes() == null ? 30 : Math.max(1, root.rotationMinutes());
            LOGGER.info("Loaded {} bounties", bounties.size());
            return true;
        } catch (Exception e) {
            LOGGER.error("Could not load {}", file, e);
            return false;
        }
    }

    private static void writeDefault(Path file) throws Exception {
        Files.createDirectories(file.getParent());

        try (InputStream in = BountyConfig.class.getResourceAsStream("/dungeonry/default_bounties.json")) {
            if (in != null) {
                Files.copy(in, file);
            } else {
                Files.writeString(file, "{ \"bounties\": [] }");
            }
        }
    }

    private static boolean valid(Bounty b) {
        if (b == null || b.id() == null || b.name() == null || b.goal() == null
                || b.goal().type() == null || b.goal().target() == null || b.goal().count() < 1
                || b.minXp() < 0 || b.maxXp() < b.minXp() || b.maxLevel() < b.minLevel()) {
            return false;
        }

        if (b.badge() != null && (!DungeonBadges.ICONS.contains(b.badge().icon())
                || b.badge().color() == null || !b.badge().color().matches("[0-9a-fA-F]{6}"))) {
            return false;
        }

        String target = b.goal().target();
        boolean tag = target.startsWith("#");
        Identifier id = Identifier.tryParse(tag ? target.substring(1) : target);

        if (id == null) {
            return false;
        }

        Registry<?> registry = switch (b.goal().type()) {
            case "kill" -> BuiltInRegistries.ENTITY_TYPE;
            case "break_block" -> BuiltInRegistries.BLOCK;
            case "deliver_item" -> BuiltInRegistries.ITEM;
            default -> null;
        };

        if (registry != null && !tag && !registry.containsKey(id)) {
            LOGGER.warn("Bounty {} targets unknown id {}", b.id(), target);
        }

        return registry != null;
    }

    public static <T> boolean matches(String target, TypedInstance<T> thing, Identifier id,
                                      ResourceKey<? extends Registry<T>> registry) {
        if (target.startsWith("#")) {
            return thing.is(TagKey.create(registry, Identifier.parse(target.substring(1))));
        }

        return id.equals(Identifier.parse(target));
    }
}