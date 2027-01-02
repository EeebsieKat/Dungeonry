package net.eeebsiekat.dungeonry.item;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.block.ModBlocks;
import net.eeebsiekat.dungeonry.item.custom.PracticeDummyItem;

public final class ModItems {
    public static final Item BOUNTY_BOARD = register("bounty_board",
            properties -> new BlockItem(ModBlocks.BOUNTY_BOARD, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    public static final Item WEAPON_RACK = register("weapon_rack",
            properties -> new BlockItem(ModBlocks.WEAPON_RACK, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    public static final Item WINTERHORN_SPEAR = register("winterhorn_spear", Item::new,
            new Item.Properties().spear(ToolMaterial.IRON,
                    0.4F, 1.35F, 0.2F, 2.5F, 11.0F,
                    6.75F, 5.1F, 11.25F, 4.6F));

    public static final Item SWORDBOARD = register("swordboard", Item::new,
            new Item.Properties().sword(ToolMaterial.IRON, 3.0F, -2.4F));

    public static final Item PRACTICE_DUMMY = register("practice_dummy", PracticeDummyItem::new,
            new Item.Properties().stacksTo(16));

    //Deco
    public static final Item SHIPS_WHEEL = register("ships_wheel",
            properties -> new BlockItem(ModBlocks.SHIPS_WHEEL, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    public static final Item SHIPS_WHEEL_CHANDELIER = register("ships_wheel_chandelier",
            properties -> new BlockItem(ModBlocks.SHIPS_WHEEL_CHANDELIER, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    public static final Item LANTERN_CHANDELIER = register("lantern_chandelier",
            properties -> new BlockItem(ModBlocks.LANTERN_CHANDELIER, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    public static final Item DECO_POT = register("deco_pot",
            properties -> new BlockItem(ModBlocks.DECO_POT, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    public static final Item DUNGEON_LANTERN = register("dungeon_lantern",
            properties -> new BlockItem(ModBlocks.DUNGEON_LANTERN, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    public static final Item DUNGEON_SOUL_LANTERN = register("dungeon_soul_lantern",
            properties -> new BlockItem(ModBlocks.DUNGEON_SOUL_LANTERN, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    public static final Item IRON_GRATE = register("iron_grate",
            properties -> new BlockItem(ModBlocks.IRON_GRATE, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    //Keys
    public static final Item DUNGEON_KEY = register("dungeon_key", Item::new,
            new Item.Properties().stacksTo(16).rarity(Rarity.EPIC));

    //Loot Chests
    public static final Item LOOT_CHEST_TIER1 = register("loot_chest_tier1",
            properties -> new BlockItem(ModBlocks.LOOT_CHEST_TIER1, properties),
            new Item.Properties().useBlockDescriptionPrefix());
    public static final Item LOOT_CHEST_TIER2 = register("loot_chest_tier2",
            properties -> new BlockItem(ModBlocks.LOOT_CHEST_TIER2, properties),
            new Item.Properties().useBlockDescriptionPrefix());
    public static final Item LOOT_CHEST_TIER3 = register("loot_chest_tier3",
            properties -> new BlockItem(ModBlocks.LOOT_CHEST_TIER3, properties),
            new Item.Properties().useBlockDescriptionPrefix());

    public static final Item CHEST_SICKLE = register("chest_sickle", Item::new,
            new Item.Properties().stacksTo(1));

    private static Item register(String name, Function<Item.Properties, Item> factory,
                                 Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Dungeonry.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    public static void register() {
    }
}