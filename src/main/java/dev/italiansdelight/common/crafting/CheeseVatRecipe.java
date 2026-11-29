package dev.italiansdelight.common.crafting;

import java.util.List;
import java.util.Optional;


import dev.italiansdelight.common.registry.ModRecipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.RegistryAccess;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.CraftingHelper;
import java.util.ArrayList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Defines a Cheese Vat recipe, including shapeless matching, JSON serialization, and network synchronization.
 */

public class CheeseVatRecipe implements Recipe<CheeseVatRecipeInput> {

    public static final RecipeSerializer<CheeseVatRecipe> SERIALIZER = new RecipeSerializer<>() {
        @Override public CheeseVatRecipe fromJson(ResourceLocation id, JsonObject json) {
            List<Ingredient> ingredients = new ArrayList<>();
            for (var value : GsonHelper.getAsJsonArray(json, "ingredients")) ingredients.add(Ingredient.fromJson(value));
            if (ingredients.isEmpty() || ingredients.size() > 3) throw new JsonSyntaxException("Cheese vat requires 1..3 ingredients");
            ItemStack result = CraftingHelper.getItemStack(GsonHelper.getAsJsonObject(json, "result"), true);
            Optional<ItemStack> container = json.has("container")
                    ? Optional.of(CraftingHelper.getItemStack(GsonHelper.getAsJsonObject(json, "container"), true))
                    : Optional.empty();
            float experience = GsonHelper.getAsFloat(json, "experience", 1.0F);
            if (!Float.isFinite(experience) || experience < 0) throw new JsonSyntaxException("Invalid vat experience");
            return new CheeseVatRecipe(id, ingredients, result, container, GsonHelper.getAsInt(json, "cookingtime", 200),
                    experience, GsonHelper.getAsInt(json, "whey", 0), GsonHelper.getAsInt(json, "whey_output", 0));
        }

        @Override public CheeseVatRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 1 || count > 3) throw new IllegalArgumentException("Invalid cheese vat ingredient count");
            List<Ingredient> ingredients = new ArrayList<>(count);
            for (int i = 0; i < count; i++) ingredients.add(Ingredient.fromNetwork(buffer));
            ItemStack result = buffer.readItem();
            Optional<ItemStack> container = buffer.readBoolean() ? Optional.of(buffer.readItem()) : Optional.empty();
            return new CheeseVatRecipe(id, ingredients, result, container, buffer.readVarInt(), buffer.readFloat(),
                    buffer.readVarInt(), buffer.readVarInt());
        }

        @Override public void toNetwork(FriendlyByteBuf buffer, CheeseVatRecipe recipe) {
            buffer.writeVarInt(recipe.ingredients.size());
            for (Ingredient ingredient : recipe.ingredients) ingredient.toNetwork(buffer);
            buffer.writeItem(recipe.result);
            buffer.writeBoolean(recipe.container.isPresent());
            recipe.container.ifPresent(buffer::writeItem);
            buffer.writeVarInt(recipe.cookingTime);
            buffer.writeFloat(recipe.experience);
            buffer.writeVarInt(recipe.wheyAmount);
            buffer.writeVarInt(recipe.wheyOutput);
        }
    };

    private final ResourceLocation id;
    @Override public ResourceLocation getId() { return id; }

    // -------------------- Immutable recipe data --------------------
    private final List<Ingredient> ingredients;
    private final ItemStack result;
    private final Optional<ItemStack> container;
    private final int cookingTime;
    private final float experience;
    private final int wheyAmount;
    private final int wheyOutput;

    public CheeseVatRecipe(
        ResourceLocation id, List<Ingredient> ingredients,
        ItemStack result,
        Optional<ItemStack> container,
        int cookingTime,
        float experience,
        int wheyAmount,
        int wheyOutput
    ) {
        this.id = id;
        this.ingredients = List.copyOf(ingredients);
        this.result = result.copy();
        this.container = container.map(ItemStack::copy);
        this.cookingTime = Math.max(1, cookingTime);
        this.experience = experience;
        this.wheyAmount = Math.max(0, wheyAmount);
        this.wheyOutput = Math.max(0, wheyOutput);
    }

    public List<Ingredient> getIngredientsList() {
        return ingredients;
    }

    public ItemStack getResultTemplate() {
        return result.copy();
    }

    public Optional<ItemStack> getContainerTemplate() {
        return container.map(ItemStack::copy);
    }

    public int getCookingTime() {
        return cookingTime;
    }

    public float getExperience() {
        return experience;
    }

    public int getWheyAmount() {
        return wheyAmount;
    }

    public boolean usesWheyFromTank() {
        return wheyAmount > 0;
    }

    public int getWheyOutput() {
        return wheyOutput;
    }

    public boolean producesWhey() {
        return wheyOutput > 0;
    }

    /**
     * Finds the machine input slots that match this recipe.
     * Ingredient order is intentionally shapeless, like Farmer's Delight's Cooking Pot.
     */
    public int[] findMatchingIngredientSlots(
        CheeseVatRecipeInput input
    ) {
        return findMatchingIngredientSlots(
            input,
            -1
        );
    }

    /**
     * Variant used by whey recipes when one input slot contains the explicit
     * Whey Bottle/Whey Bucket resource. The ignored slot is satisfied by the
     * whey requirement itself and is not part of the normal ingredient list.
     */
    public int[] findMatchingIngredientSlots(
        CheeseVatRecipeInput input,
        int ignoredSlot
    ) {
        int nonEmptySlots = 0;

        for (int slot = 0; slot < 3; slot++) {
            if (
                slot != ignoredSlot
                && !input.getItem(slot).isEmpty()
            ) {
                nonEmptySlots++;
            }
        }

        if (nonEmptySlots != ingredients.size()) {
            return null;
        }

        int[] matchedSlots =
            new int[ingredients.size()];

        boolean[] usedSlots =
            new boolean[3];

        if (
            ignoredSlot >= 0
            && ignoredSlot < usedSlots.length
        ) {
            usedSlots[ignoredSlot] = true;
        }

        if (findMatches(
            input,
            0,
            usedSlots,
            matchedSlots
        )) {
            return matchedSlots;
        }

        return null;
    }

    // Backtracking: each ingredient is tested against an unused slot,
    // so the ingredient order across the three inputs does not matter.
    private boolean findMatches(
        CheeseVatRecipeInput input,
        int ingredientIndex,
        boolean[] usedSlots,
        int[] matchedSlots
    ) {
        if (ingredientIndex >= ingredients.size()) {
            return true;
        }

        Ingredient ingredient =
            ingredients.get(ingredientIndex);

        for (int slot = 0; slot < 3; slot++) {
            if (usedSlots[slot]) {
                continue;
            }

            ItemStack stack =
                input.getItem(slot);

            if (
                !stack.isEmpty()
                && ingredient.test(stack)
            ) {
                usedSlots[slot] = true;
                matchedSlots[ingredientIndex] = slot;

                if (findMatches(
                    input,
                    ingredientIndex + 1,
                    usedSlots,
                    matchedSlots
                )) {
                    return true;
                }

                usedSlots[slot] = false;
            }
        }

        return false;
    }

    // -------------------- Minecraft Recipe contract --------------------
    @Override
    public boolean matches(
        CheeseVatRecipeInput input,
        Level level
    ) {
        /*
         * Ingredient matching itself stays independent from the container.
         * CheeseVatBlockEntity may use the container slot only to disambiguate
         * otherwise identical recipes (for example Mozzarella vs Scamorza).
         * A recipe that simply needs packaging can still cook first and wait
         * for its container afterwards.
         *
         * Whey recipes are selected by CheeseVatBlockEntity because their
         * validity depends on machine state (flow toggle + tank amount) and
         * on the optional explicit Whey Bottle/Whey Bucket source.
         */
        return wheyAmount <= 0
            && findMatchingIngredientSlots(input) != null;
    }

    @Override
    public ItemStack assemble(CheeseVatRecipeInput input, RegistryAccess registries) {
        return assemble(input);
    }

    public ItemStack assemble(CheeseVatRecipeInput input) {
        return result.copy();
    }

    @Override
    public RecipeSerializer<? extends Recipe<CheeseVatRecipeInput>>
    getSerializer() {
        return ModRecipes.CHEESE_VAT_SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<CheeseVatRecipeInput>>
    getType() {
        return ModRecipes.CHEESE_VAT_TYPE;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= ingredients.size();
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
        return true;
    }

    @Override
    public String getGroup() {
        return "cheese_vat";
    }

}
