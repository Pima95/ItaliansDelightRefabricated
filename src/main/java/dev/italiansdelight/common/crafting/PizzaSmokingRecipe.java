package dev.italiansdelight.common.crafting;

import dev.italiansdelight.common.pizza.PizzaBaking;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategories;

/** Smoker counterpart of PizzaSmeltingRecipe, with the same lossless result. */
public final class PizzaSmokingRecipe extends AbstractCookingRecipe {
    public static final RecipeSerializer<PizzaSmokingRecipe> SERIALIZER =
            new AbstractCookingRecipe.Serializer<>(PizzaSmokingRecipe::new, 600);

    public PizzaSmokingRecipe(String group, CookingBookCategory category,
                              Ingredient ingredient, ItemStack result,
                              float experience, int cookingTime) {
        super(group, category, ingredient, result, experience, cookingTime);
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, net.minecraft.core.HolderLookup.Provider registries) {
        return PizzaBaking.previewCookedPizza(input.item());
    }

    @Override
    protected Item furnaceIcon() {
        return Items.SMOKER;
    }

    @Override
    public RecipeType<? extends AbstractCookingRecipe> getType() {
        return RecipeType.SMOKING;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.SMOKER_FOOD;
    }

    @Override
    public RecipeSerializer<PizzaSmokingRecipe> getSerializer() {
        return SERIALIZER;
    }
}
