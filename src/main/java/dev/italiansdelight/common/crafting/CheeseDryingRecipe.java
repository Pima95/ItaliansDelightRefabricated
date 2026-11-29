package dev.italiansdelight.common.crafting;


import dev.italiansdelight.common.registry.ModRecipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import com.google.gson.JsonObject;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Data-driven hanging/drying transformation.
 *
 * Registration is implemented now so JEI and the future Cheese Hook can use
 * the same recipe source. The hook itself is a later implementation step.
 */
public final class CheeseDryingRecipe
    implements Recipe<Container> {

    public static final RecipeSerializer<CheeseDryingRecipe> SERIALIZER = new RecipeSerializer<>() {
        @Override public CheeseDryingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new CheeseDryingRecipe(id, Ingredient.fromJson(GsonHelper.getNonNull(json, "ingredient")),
                    CraftingHelper.getItemStack(GsonHelper.getAsJsonObject(json, "result"), true),
                    GsonHelper.getAsInt(json, "dryingtime"));
        }

        @Override public CheeseDryingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new CheeseDryingRecipe(id, Ingredient.fromNetwork(buffer), buffer.readItem(), buffer.readVarInt());
        }

        @Override public void toNetwork(FriendlyByteBuf buffer, CheeseDryingRecipe recipe) {
            recipe.ingredient.toNetwork(buffer);
            buffer.writeItem(recipe.result);
            buffer.writeVarInt(recipe.dryingTime);
        }
    };

    private final ResourceLocation id;

    @Override public ResourceLocation getId() { return id; }

    private final Ingredient ingredient;
    private final ItemStack result;
    private final int dryingTime;

    public CheeseDryingRecipe(
        ResourceLocation id, Ingredient ingredient,
        ItemStack result,
        int dryingTime
    ) {
        this.id = id;
        this.ingredient = ingredient;
        this.result = result.copy();
        this.dryingTime =
            Math.max(
                1,
                dryingTime
            );
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public ItemStack getResultTemplate() {
        return result.copy();
    }

    public int getDryingTime() {
        return dryingTime;
    }

    @Override
    public boolean matches(
        Container input,
        Level level
    ) {
        return ingredient.test(
            input.getItem(0)
        );
    }

    @Override
    public ItemStack assemble(Container input, RegistryAccess registries) {
        return assemble(input);
    }

    public ItemStack assemble(Container input) {
        return result.copy();
    }

    @Override
    public RecipeSerializer<? extends Recipe<Container>>
    getSerializer() {
        return ModRecipes.CHEESE_DRYING_SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<Container>>
    getType() {
        return ModRecipes.CHEESE_DRYING_TYPE;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return result.copy();
    }


    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String getGroup() {
        return "cheese_drying";
    }

}
