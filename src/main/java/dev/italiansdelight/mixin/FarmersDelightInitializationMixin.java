package dev.italiansdelight.mixin;

import dev.italiansdelight.ItaliansDelight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.FarmersDelight;

/** Fabric's main entrypoint order does not guarantee dependencies initialize first.
 * FDR 1.21.1 registers its suppliers eagerly; touching its cabinets too early
 * recursively initializes its blocks and items. Run our registration only after
 * FDR completes, still during Fabric's registry-mutable initialization phase.
 */
@Mixin(value = FarmersDelight.class, remap = false)
public abstract class FarmersDelightInitializationMixin {
    @Inject(method = "onInitialize", at = @At("RETURN"), remap = false)
    private void italiansdelight$initializeAddon(CallbackInfo ci) {
        ItaliansDelight.initializeAfterFarmersDelight();
    }
}
