package dev.italiansdelight.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.italiansdelight.common.pizza.PizzaBaking;
import dev.italiansdelight.common.pizza.PizzaFurnaceRemainders;
import dev.italiansdelight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import dev.italiansdelight.common.crafting.PizzaSmeltingRecipe;
import dev.italiansdelight.common.crafting.PizzaSmokingRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keep the standard vanilla smelting/smoking mechanics (fuel, clock, XP,
 * menu and hoppers), but complete pizza transactions with all original
 * data and the same returned-bowl policy as the dedicated Pizza Oven.
 *
 * <p>Hook only the ACTUAL successful burn call; not the recipe lookup or
 * the cook-time update. This prevents remainders on aborted/blocked cooks.
 * The normal canBurn check has already compared the fully data-aware recipe
 * result with the output ItemStack and verified there is space.
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class PizzaVanillaFurnaceMixin {
    @WrapOperation(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/item/crafting/SingleRecipeInput;Lnet/minecraft/core/NonNullList;I)Z"
            )
    )
    private static boolean italiansdelight$preservePizzaOnBurn(
            RegistryAccess registries,
            RecipeHolder<? extends AbstractCookingRecipe> recipe,
            SingleRecipeInput recipeInput,
            NonNullList<ItemStack> items,
            int maxCount,
            Operation<Boolean> original,
            @Local(argsOnly = true) ServerLevel level,
            @Local(argsOnly = true) BlockPos pos
    ) {
        // In 1.21.11 vanilla burn assembles the actual recipe itself and
        // returns a success flag. Capture the remainders before it shrinks
        // the input; the pizza serializer already supplies the cooked stack.
        var baked = recipe != null
                && (recipe.value() instanceof PizzaSmeltingRecipe
                    || recipe.value() instanceof PizzaSmokingRecipe)
                && recipeInput.item().is(ModItems.RAW_PIZZA)
                ? PizzaBaking.finish(recipeInput.item(), PizzaBaking.MAX_PROGRESS)
                : java.util.Optional.<PizzaBaking.BakingResult>empty();

        boolean success = original.call(registries, recipe, recipeInput, items, maxCount);
        if (success && baked.isPresent()) {
            for (ItemStack containers : baked.get().containers()) {
                PizzaFurnaceRemainders.deliver(level, pos, containers);
            }
        }
        return success;
    }
}
