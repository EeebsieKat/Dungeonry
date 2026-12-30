package net.eeebsiekat.dungeonry.dungeon;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import net.fabricmc.loader.api.FabricLoader;

public final class ExoticWeapons {
    private record Weapon(String item, String name, String color, List<String> lore,
                          Map<String, Integer> enchantments, boolean unbreakable, int weight) { }

    private record Root(List<Weapon> weapons) { }

    private static final String DEFAULT = """
            {
              "weapons": [
                {
                  "item": "dungeonry:winterhorn_spear",
                  "name": "Skyfang",
                  "color": "#55FFFF",
                  "lore": ["It has never touched the ground"],
                  "enchantments": { "dungeonry:skyward": 3, "minecraft:sharpness": 4 },
                  "unbreakable": true,
                  "weight": 1
                },
                {
                  "item": "minecraft:diamond_sword",
                  "name": "Tidebreaker",
                  "color": "#3399FF",
                  "lore": ["Still wet from the Cistern"],
                  "enchantments": { "minecraft:sharpness": 6, "minecraft:looting": 3 },
                  "unbreakable": false,
                  "weight": 2
                },
                {
                  "item": "minecraft:bow",
                  "name": "Drowned Choir",
                  "color": "#AA66FF",
                  "lore": ["It hums before it fires"],
                  "enchantments": { "minecraft:power": 6, "minecraft:infinity": 1, "minecraft:flame": 1 },
                  "unbreakable": false,
                  "weight": 2
                }
              ]
            }
            """;

    private static List<Weapon> weapons = List.of();

    public static boolean load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("dungeonry/exotic_weapons.json");

        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT);
            }

            weapons = List.copyOf(new Gson().fromJson(Files.readString(file), Root.class).weapons());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    static ItemStack roll(MinecraftServer server, RandomSource random) {
        int total = weapons.stream().mapToInt(weapon -> Math.max(1, weapon.weight())).sum();

        if (total == 0) {
            return ItemStack.EMPTY;
        }

        int pick = random.nextInt(total);

        for (Weapon weapon : weapons) {
            pick -= Math.max(1, weapon.weight());

            if (pick < 0) {
                return build(server, weapon);
            }
        }

        return ItemStack.EMPTY;
    }

    private static ItemStack build(MinecraftServer server, Weapon weapon) {
        try {
            ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(weapon.item())));

            if (stack.isEmpty()) {
                System.out.println("Unknown exotic weapon item: " + weapon.item());
                return stack;
            }

            int color = weapon.color() == null ? 0xFFAA00 : Integer.parseInt(weapon.color().substring(1), 16);
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(weapon.name())
                    .withStyle(Style.EMPTY.withColor(color).withItalic(false)));

            if (weapon.lore() != null) {
                List<Component> lines = weapon.lore().stream()
                        .<Component>map(Component::literal)
                        .toList();
                stack.set(DataComponents.LORE, new ItemLore(lines));
            }

            if (weapon.enchantments() != null) {
                weapon.enchantments().forEach((id, level) -> server.registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT)
                        .get(ResourceKey.create(Registries.ENCHANTMENT, Identifier.parse(id)))
                        .ifPresent(enchantment -> stack.enchant(enchantment, level)));
            }

            if (weapon.unbreakable()) {
                stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
            }

            return stack;
        } catch (Exception e) {
            e.printStackTrace();
            return ItemStack.EMPTY;
        }
    }
}