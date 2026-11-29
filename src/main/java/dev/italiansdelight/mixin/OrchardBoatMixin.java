package dev.italiansdelight.mixin;

import dev.italiansdelight.common.registry.ModBoats;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Preserve vanilla fall damage and drops, selecting the planks from IDR's entity type. */
@Mixin(Boat.class)
public abstract class OrchardBoatMixin {
    @Redirect(method = "checkFallDamage", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/vehicle/Boat$Type;getPlanks()Lnet/minecraft/world/level/block/Block;"))
    private Block italiansdelight$orchardPlanks(Boat.Type variant) {
        return ModBoats.planksFor((Boat)(Object)this, variant.getPlanks());
    }
}
