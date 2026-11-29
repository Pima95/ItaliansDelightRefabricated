package dev.italiansdelight.common.crafting;

import dev.italiansdelight.common.pizza.PizzaBaking;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;

/** Dynamic cooking result retains the pizza's original composition. */
public final class PizzaSmeltingRecipe extends AbstractCookingRecipe {
    public static final RecipeSerializer<PizzaSmeltingRecipe> SERIALIZER =
        new SimpleCookingSerializer<>(PizzaSmeltingRecipe::new, 200);

    public PizzaSmeltingRecipe(ResourceLocation id, String group, CookingBookCategory category,
            Ingredient ingredient, ItemStack result, float experience, int cookingTime) {
        super(RecipeType.SMELTING, id, group, category, ingredient, result, experience, cookingTime);
    }

    @Override public ItemStack assemble(Container input, RegistryAccess registries) {
        return PizzaBaking.previewCookedPizza(input.getItem(0));
    }

    @Override public ItemStack getToastSymbol() { return new ItemStack(Items.FURNACE); }

    @Override public RecipeSerializer<PizzaSmeltingRecipe> getSerializer() { return SERIALIZER; }
}
