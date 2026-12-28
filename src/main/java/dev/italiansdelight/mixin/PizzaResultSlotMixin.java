package dev.italiansdelight.mixin;

import dev.italiansdelight.common.advancement.AdvancementEvents;
import dev.italiansdelight.common.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public abstract class PizzaResultSlotMixin {
    @Shadow @Final private CraftingContainer craftSlots;

    // Inspect the real inputs before vanilla consumes them, including shift-click crafting.
    @Inject(method = "onTake", at = @At("HEAD"))
    private void italiansdelight$reassembled(Player player, ItemStack carried, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        int slices = 0;
        for (int i = 0; i < craftSlots.getContainerSize(); i++) {
            ItemStack input = craftSlots.getItem(i);
            if (input.isEmpty()) continue;
            if (!input.is(ModItems.PIZZA_SLICE)) return;
            ++slices;
        }
        // Only a valid result can be taken from this slot; four slices are the reassembly recipe.
        if (slices == 4) AdvancementEvents.award(serverPlayer, "pizza/united_we_pizza", "reassembled");
    }
}
