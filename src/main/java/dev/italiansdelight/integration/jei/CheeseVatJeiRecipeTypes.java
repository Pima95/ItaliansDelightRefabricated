package dev.italiansdelight.integration.jei;

import mezz.jei.api.recipe.RecipeType;

import dev.italiansdelight.common.crafting.CheeseVatRecipe;
import dev.italiansdelight.common.registry.ModRecipes;

/**
 * Defines the JEI recipe types used to display Cheese Vat processing recipes.
 */

public final class CheeseVatJeiRecipeTypes {

    private CheeseVatJeiRecipeTypes() {
    }

    public static final RecipeType<CheeseVatRecipe> CHEESE_VAT =
        RecipeType.create("italiansdelight", "cheese_vat", CheeseVatRecipe.class);
}