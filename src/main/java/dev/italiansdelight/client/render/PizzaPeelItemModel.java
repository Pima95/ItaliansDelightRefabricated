package dev.italiansdelight.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.italiansdelight.common.registry.ModDataComponents;
import dev.italiansdelight.common.registry.ModRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Native Fabric built-in item renderer: render the approved geometry and actual held cargo. */
public final class PizzaPeelItemModel {
    private static final ResourceLocation EMPTY = ModRegistries.id("item/pizza_peel_empty");
    private static final ResourceLocation LOADED = ModRegistries.id("item/pizza_peel_loaded");
    private PizzaPeelItemModel() {}

    public static void render(ItemStack peel, ItemDisplayContext context, PoseStack stack,
            MultiBufferSource buffers, int light, int overlay) {
        var mc = Minecraft.getInstance();
        var cargo = ModDataComponents.get(peel, ModDataComponents.PEEL_CARGO);
        boolean hand = switch (context) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> true;
            default -> false;
        };
        boolean left = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        boolean loaded = hand && cargo != null && !cargo.pizza().isEmpty();
        BakedModel geometry = ((FabricBakedModelManager) mc.getModelManager()).getModel(loaded ? LOADED : EMPTY);
        stack.pushPose();
        stack.translate(0.5F, 0.5F, 0.5F);
        mc.getItemRenderer().render(peel, context, left, stack, buffers, light, overlay, geometry);
        if (loaded) {
            geometry.getTransforms().getTransform(context).apply(left, stack);
            stack.translate(0, 7.75F/16F - 0.5F, -5.5F/16F - 0.5F);
            stack.mulPose(Axis.XP.rotationDegrees(-90));
            stack.scale(0.40F, 0.40F, 0.055F);
            mc.getItemRenderer().renderStatic(cargo.pizza(), ItemDisplayContext.NONE, light, overlay, stack, buffers, mc.level, 0);
        }
        stack.popPose();
    }
}
