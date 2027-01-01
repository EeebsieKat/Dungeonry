package net.eeebsiekat.dungeonry.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import net.eeebsiekat.dungeonry.Dungeonry;

public final class ModTags {
    public static final TagKey<Item> SKYWARD_ENCHANTABLE =
            TagKey.create(Registries.ITEM, Dungeonry.id("enchantable/skyward"));

    public static final TagKey<Item> RACKABLE =
            TagKey.create(Registries.ITEM, Dungeonry.id("rackable"));
}