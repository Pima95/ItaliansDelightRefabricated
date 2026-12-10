package dev.italiansdelight.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.italiansdelight.common.crafting.PizzaSmeltingRecipe;
import dev.italiansdelight.common.crafting.PizzaSmokingRecipe;
import dev.italiansdelight.common.pizza.PizzaBaking;
import dev.italiansdelight.common.pizza.PizzaFurnaceRemainders;
import dev.italiansdelight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla 1.21.1 uses static recipe results in canBurn and burn, unlike NeoForge.
 * Preserve the actual pizza components for both the capacity check and commit.
 * Ordinary furnace recipes retain exactly their vanilla code path. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class PizzaVanillaFurnaceMixin {
    private static boolean italiansdelight$isPizzaRecipe(RecipeHolder<?> recipe, NonNullList<ItemStack> items) {
        return recipe != null && items.get(0).is(ModItems.RAW_PIZZA)
            && (recipe.value() instanceof PizzaSmeltingRecipe || recipe.value() instanceof PizzaSmokingRecipe);
    }

    private static boolean italiansdelight$fits(ItemStack result, ItemStack existing, int limit) {
        if (result.isEmpty()) return false;
        int maximum = Math.min(limit, result.getMaxStackSize());
        if (existing.isEmpty()) return result.getCount() <= maximum;
        return ItemStack.isSameItemSameComponents(existing, result)
            && existing.getCount() + result.getCount() <= Math.min(maximum, existing.getMaxStackSize());
    }

    @Inject(method = "canBurn", at = @At("HEAD"), cancellable = true)
    private static void italiansdelight$canBurnPizza(RegistryAccess registries, RecipeHolder<?> recipe,
            NonNullList<ItemStack> items, int maxStackSize, CallbackInfoReturnable<Boolean> cir) {
        if (italiansdelight$isPizzaRecipe(recipe, items)) {
            cir.setReturnValue(italiansdelight$fits(PizzaBaking.previewCookedPizza(items.get(0)),
                    items.get(2), maxStackSize));
        }
    }

    @Inject(method = "burn", at = @At("HEAD"), cancellable = true)
    private static void italiansdelight$burnPizza(RegistryAccess registries, RecipeHolder<?> recipe,
            NonNullList<ItemStack> items, int maxStackSize, CallbackInfoReturnable<Boolean> cir) {
        if (!italiansdelight$isPizzaRecipe(recipe, items)) return;
        ItemStack result = PizzaBaking.previewCookedPizza(items.get(0));
        ItemStack existing = items.get(2);
        if (!italiansdelight$fits(result, existing, maxStackSize)) {
            cir.setReturnValue(false);
            return;
        }
        if (existing.isEmpty()) items.set(2, result);
        else existing.grow(result.getCount());
        items.get(0).shrink(1);
        cir.setReturnValue(true);
    }

    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/core/NonNullList;I)Z"))
    private static boolean italiansdelight$deliverPizzaRemainders(
            RegistryAccess registries, RecipeHolder<?> recipe, NonNullList<ItemStack> items,
            int maxStackSize, Operation<Boolean> original,
            @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        var baked = italiansdelight$isPizzaRecipe(recipe, items)
            ? PizzaBaking.finish(items.get(0), PizzaBaking.MAX_PROGRESS)
            : java.util.Optional.<PizzaBaking.BakingResult>empty();
        boolean success = original.call(registries, recipe, items, maxStackSize);
        if (success && level instanceof ServerLevel server && baked.isPresent()) {
            for (ItemStack containers : baked.get().containers()) {
                PizzaFurnaceRemainders.deliver(server, pos, containers);
            }
        }
        return success;
    }
}
