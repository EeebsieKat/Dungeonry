package net.eeebsiekat.dungeonry.dungeon;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.gson.Gson;

import net.fabricmc.loader.api.FabricLoader;

public final class DungeonTypes {
    public record Type(String id, String name, String structure, List<String> floors) { }

    private record Root(List<Type> dungeons) { }

    private static final String DEFAULT = """
            {
              "dungeons": [
                { "id": "test", "name": "Test Dungeon", "structure": "dungeonry:test_room" },
                { "id": "cistern", "name": "Sunken Cistern", "structure": "dungeonry:cistern/start" },
                { "id": "tavern", "name": "Tavern Cellar", "structure": "dungeonry:tavern/start",
                  "floors": ["dungeonry:tavern/start", "dungeonry:spider/start"] }
              ]
            }
            """;

    private static List<Type> types = List.of();

    public static Type byId(String id) {
        return types.stream().filter(type -> type.id().equals(id)).findFirst().orElse(null);
    }

    public static boolean load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("dungeonry/dungeons.json");

        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT);
            }

            types = List.copyOf(new Gson().fromJson(Files.readString(file), Root.class).dungeons());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}