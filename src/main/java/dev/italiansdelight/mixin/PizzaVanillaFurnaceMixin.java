package dev.italiansdelight.mixin;

import dev.italiansdelight.common.pizza.PizzaBaking;
import dev.italiansdelight.common.pizza.PizzaFurnaceRemainders;
import dev.italiansdelight.common.registry.ModItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Forge patches burn into an instance method and assembles using the real input.
 * Return containers only after the actual cooking transaction succeeds. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class PizzaVanillaFurnaceMixin {
    @Invoker("burn")
    public abstract boolean italiansdelight$invokeBurn(RegistryAccess registries, Recipe<?> recipe,
                                     NonNullList<ItemStack> items, int maxStackSize);

    @Redirect(method = "serverTick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/item/crafting/Recipe;Lnet/minecraft/core/NonNullList;I)Z"))
    private static boolean italiansdelight$preservePizzaOnBurn(
            AbstractFurnaceBlockEntity furnace, RegistryAccess registries,
            Recipe<?> recipe, NonNullList<ItemStack> items, int maxStackSize) {
        ItemStack input = items.get(0);
        var baked = input.is(ModItems.RAW_PIZZA)
            ? PizzaBaking.finish(input, PizzaBaking.MAX_PROGRESS)
            : java.util.Optional.<PizzaBaking.BakingResult>empty();
        boolean success = ((PizzaVanillaFurnaceMixin) (Object) furnace)
            .italiansdelight$invokeBurn(registries, recipe, items, maxStackSize);
        if (success && furnace.getLevel() instanceof ServerLevel server
                && items.get(2).is(ModItems.COOKED_PIZZA) && baked.isPresent()) {
            for (ItemStack containers : baked.get().containers()) {
                PizzaFurnaceRemainders.deliver(server, furnace.getBlockPos(), containers);
            }
        }
        return success;
    }
}
