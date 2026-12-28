package dev.italiansdelight.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.italiansdelight.common.advancement.AdvancementEvents;
import dev.italiansdelight.common.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BoneMealItem.class)
public abstract class OliveBoneMealMixin {
    @WrapMethod(method = "useOn")
    private InteractionResult italiansdelight$growAncientOlive(UseOnContext context,
            Operation<InteractionResult> original) {
        var level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean olive = context.getPlayer() instanceof ServerPlayer
                && level.getBlockState(pos).is(ModBlocks.OLIVE_SAPLING);
        InteractionResult result = original.call(context);
        if (olive && context.getPlayer() instanceof ServerPlayer player && result.consumesAction()) {
            // The monumental trunk has a 2x2 bole across its first two layers.
            for (int x = -1; x <= 0; x++) {
                for (int z = -1; z <= 0; z++) {
                    boolean ancient = true;
                    for (int dx = 0; dx < 2; dx++)
                        for (int dz = 0; dz < 2; dz++)
                            for (int dy = 0; dy < 2; dy++)
                                ancient &= level.getBlockState(pos.offset(x + dx, dy, z + dz)).is(ModBlocks.OLIVE_LOG);
                    if (ancient) {
                        AdvancementEvents.award(player, "agriculture/ancient_olive", "grown");
                        return result;
                    }
                }
            }
        }
        return result;
    }
}
