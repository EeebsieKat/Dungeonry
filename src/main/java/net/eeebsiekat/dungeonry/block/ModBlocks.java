package net.eeebsiekat.dungeonry.block;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.block.custom.BountyBoardBlock;
import net.eeebsiekat.dungeonry.block.custom.DungeonDoorBlock;

public final class ModBlocks {
    public static final Block BOUNTY_BOARD = register("bounty_board", BountyBoardBlock::new,
            BlockBehaviour.Properties.of().strength(2.0F).sound(BlockSoundSets.WOOD));

    public static final Block DUNGEON_DOOR = register("dungeon_door", DungeonDoorBlock::new,
            BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).noOcclusion().noLootTable());

    public static final Block SHIPS_WHEEL = register("ships_wheel", Block::new,
            BlockBehaviour.Properties.of().strength(2.0F).sound(BlockSoundSets.WOOD));

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Dungeonry.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    public static void register() {
    }
}