package net.eeebsiekat.dungeonry.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;

import net.eeebsiekat.dungeonry.item.ModItems;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries,
                                                  BootstrapContext<Recipe<?>> recipes,
                                                  BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                shaped(RecipeCategory.DECORATIONS, ModItems.BOUNTY_BOARD)
                        .pattern("PPP")
                        .pattern("PNP")
                        .pattern("PPP")
                        .define('P', ItemTags.PLANKS)
                        .define('N', Items.PAPER)
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(output);

                shaped(RecipeCategory.COMBAT, ModItems.WINTERHORN_SPEAR)
                        .pattern("  H")
                        .pattern(" # ")
                        .pattern("#  ")
                        .define('H', Items.GOAT_HORN)
                        .define('#', Items.STICK)
                        .unlockedBy("has_goat_horn", has(Items.GOAT_HORN))
                        .save(output);

                shaped(RecipeCategory.MISC, ModItems.PRACTICE_DUMMY)
                        .pattern("H")
                        .pattern("F")
                        .define('H', Items.HAY_BLOCK)
                        .define('F', ItemTags.WOODEN_FENCES)
                        .unlockedBy("has_hay_block", has(Items.HAY_BLOCK))
                        .save(output);
            }
        };
    }

    @Override
    public String getName() {
        return "Dungeonry Recipes";
    }
}