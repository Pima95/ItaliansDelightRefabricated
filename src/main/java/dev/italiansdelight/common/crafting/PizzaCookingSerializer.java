package dev.italiansdelight.common.crafting;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

/** Use vanilla's exact legacy cooking JSON and packet formats, but instantiate the dynamic IDR recipe. */
public final class PizzaCookingSerializer<T extends AbstractCookingRecipe, V extends AbstractCookingRecipe>
        implements RecipeSerializer<T> {
    @FunctionalInterface
    public interface Factory<R> {
        R create(ResourceLocation id, String group, CookingBookCategory category,
                 Ingredient ingredient, ItemStack result, float experience, int cookingTime);
    }

    private final Factory<T> factory;
    private final RecipeSerializer<V> vanilla;

    public PizzaCookingSerializer(Factory<T> factory, RecipeSerializer<V> vanilla) {
        this.factory = factory;
        this.vanilla = vanilla;
    }

    private T adapt(V recipe) {
        return factory.create(recipe.getId(), recipe.getGroup(), recipe.category(),
                recipe.getIngredients().get(0), recipe.getResultItem(RegistryAccess.EMPTY).copy(),
                recipe.getExperience(), recipe.getCookingTime());
    }

    @Override public T fromJson(ResourceLocation id, JsonObject json) {
        return adapt(vanilla.fromJson(id, json));
    }

    @Override public T fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        V decoded = vanilla.fromNetwork(id, buffer);
        return decoded == null ? null : adapt(decoded);
    }

    @Override public void toNetwork(FriendlyByteBuf buffer, T recipe) {
        buffer.writeUtf(recipe.getGroup());
        buffer.writeEnum(recipe.category());
        recipe.getIngredients().get(0).toNetwork(buffer);
        buffer.writeItem(recipe.getResultItem(RegistryAccess.EMPTY));
        buffer.writeFloat(recipe.getExperience());
        buffer.writeVarInt(recipe.getCookingTime());
    }
}
