package com.vomiter.mobsshields.data;

import com.vomiter.mobsshields.registry.ShieldItems;
import net.minecraft.data.PackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;
public final class ShieldRecipes extends RecipeProvider {
    public ShieldRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) { super(output, lookup); }
    @Override
    protected void buildRecipes(RecipeOutput recipes) {
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ShieldItems.WITHER_RIB_SHIELD.get())
                .pattern("BKB").pattern("BSB").pattern(" B ")
                .define('B', Items.BONE).define('K', Items.WITHER_SKELETON_SKULL).define('S', Items.SHIELD)
                .unlockedBy("has_wither_skeleton_skull", has(Items.WITHER_SKELETON_SKULL)).save(recipes);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ShieldItems.ROTTEN_FLESH_SHIELD.get())
                .pattern("BFB")
                .pattern("FSF")
                .pattern(" F ")
                .define('B', Items.BONE)
                .define('F', Items.ROTTEN_FLESH)
                .define('S', Items.SHIELD)
                .unlockedBy("has_rotten_flesh", has(Items.ROTTEN_FLESH)).save(recipes);
    }
}
