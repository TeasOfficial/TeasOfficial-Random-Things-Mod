package com.nekogan.teasofficial.datagen.recipes;

import com.nekogan.teasofficial.item.VajraItem;
import com.nekogan.teasofficial.registry.ModRegistry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;

import java.util.function.Consumer;

public class VajraRepices extends RecipeProvider {
    public VajraRepices(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModRegistry.VAJRA_ITEM.get())
                .requires(Items.NETHERITE_PICKAXE)
                .requires(Items.NETHER_STAR)
                .requires(Items.CONDUIT)
                .requires(Items.SCULK_CATALYST)
                .unlockedBy("has_log", has(ItemTags.LOGS))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("teasofficial", "vajra"));
    }
}
