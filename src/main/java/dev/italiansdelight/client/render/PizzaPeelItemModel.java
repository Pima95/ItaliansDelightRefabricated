package dev.italiansdelight.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.italiansdelight.common.pizza.PizzaPeelCargo;
import dev.italiansdelight.common.registry.ModDataComponents;
import dev.italiansdelight.common.registry.ModItems;
import java.util.function.Consumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * Displays the real ItemStack from peel_cargo on the blade, only while held.
 *
 * <p>Crucial: a LOADED peel has the exact same vanilla hand transformations
 * as the approved EMPTY peel. Only its JSON cuboids are rotated by -90 degrees
 * about the handle grip (see pizza_peel_loaded.json). Therefore its grip
 * stays attached to the character's hand in all contexts; there is no second
 * global hand pose to compensate or accidentally apply twice.
 *
 * <p>All geometry is still rendered by Minecraft's normal baked item model.
 * Only the real pizza item receives a small additional overlay layer.
 */
public record PizzaPeelItemModel(ItemModel peelModel) implements ItemModel {
    /*
     * Loaded blade is x=4..12, y=6.25..7.25, z=-12..1,
     * and its top face is y=7.25 (model pixels). ItemStackRenderState is
     * submitted in MODEL SPACE (vertices in pixels/16). Do NOT subtract 8:
     * the item render pipeline already applies its own centering.
     *
     * This was the source of the persistent "pizza at the feet" glitch:
     * the old code subtracted 8 from each blade coordinate, shifting the
     * child model by half a block from the actual peel!
     *
     * Center is (8, 7.25 + 0.5, -5.5) pixels. +0.5px lifts pizza just
     * above the steel. The pizza's model uses its actual registered item.
     */
    private static final float CARGO_X = 8.0F / 16.0F;
    private static final float CARGO_Y = 7.75F / 16.0F;
    private static final float CARGO_Z = -5.5F / 16.0F;
    private static final float PIZZA_SCALE = 0.40F;
    private static final float PIZZA_DEPTH = 0.055F;
    private static final CargoRenderer CARGO_RENDERER = new CargoRenderer();

    /*
     * Keep these transforms identical to the corresponding entries in
     * models/item/pizza_peel_loaded.json. The 3D geometry and pizza position
     * are already approved. Only third-person X translation is adjusted to
     * put the wooden shaft through the player's fist. Both layers share it.
     * First-person transforms stay untouched.
     */
    // Vanilla ItemInHandLayer FIRST applies X=-90 and Y=180 before the
    // baked item transform. Our loaded blade is ALREADY horizontal (XZ).
    // Another X=-90 here sends its front -Z out in front and its top +Y
    // upwards in world space. This is derived from the vanilla spear's
    // in-hand grip convention, not from screen-space pixel guessing.
    // THIRD PERSON ONLY: the previous X=-90 pose pointed the loaded
    // blade back towards/under the player while the handle crossed the
    // chest. Y=180 turns the blade to the opposite horizontal direction
    // without flipping its upper (+Y) face: the real pizza stays on top.
    // The 180-degree turn is around the item's center; the wooden grip
    // lies on x=8/z=8 so it remains on the pivot line.
    //
    // ItemInHandLayer applies an arm transform before display transforms:
    // positive local Z translation lowers this pose. Move Z 5 -> 8
    // (3 model pixels down) without introducing any lateral adjustment.
    // These transforms MUST match pizza_peel_loaded.json exactly, because
    // the baked peel model and the cargo layer are separate render layers.
    // Never change the approved FIRST_PERSON transforms below.
    private static final ItemTransform THIRD_PERSON_RIGHT =
            transform(-90, -180, 0, 0, 2, 2, 0.8F);
    private static final ItemTransform THIRD_PERSON_LEFT =
            transform(-90, -180, 0, 0, 2, 2, 0.8F);
    private static final ItemTransform FIRST_PERSON_RIGHT =
            transform(0, -15, 25, 0, 3, 1, 0.7F);
    private static final ItemTransform FIRST_PERSON_LEFT =
            transform(0, -15, 25, 0, 3, 1, 0.7F);

    private static ItemTransform transform(
            float rx, float ry, float rz,
            float tx, float ty, float tz, float scale
    ) {
        return new ItemTransform(
                new Vector3f(rx, ry, rz),
                new Vector3f(tx / 16.0F, ty / 16.0F, tz / 16.0F),
                new Vector3f(scale, scale, scale));
    }

    private static @Nullable ItemTransform handTransform(ItemDisplayContext context) {
        return switch (context) {
            case THIRD_PERSON_RIGHT_HAND -> THIRD_PERSON_RIGHT;
            case THIRD_PERSON_LEFT_HAND -> THIRD_PERSON_LEFT;
            case FIRST_PERSON_RIGHT_HAND -> FIRST_PERSON_RIGHT;
            case FIRST_PERSON_LEFT_HAND -> FIRST_PERSON_LEFT;
            default -> null;
        };
    }

    @Override
    public void update(
            ItemStackRenderState output, ItemStack peel, ItemModelResolver resolver,
            ItemDisplayContext context, @Nullable ClientLevel level,
            @Nullable ItemOwner owner, int seed
    ) {
        // Minecraft selects baked pizza_peel_loaded cuboids only for a loaded
        // hand-held peel; GUI, hotbar, frames and drops use the approved model.
        // Always use standard item rendering for the peel itself.
        peelModel.update(output, peel, resolver, context, level, owner, seed);

        ItemTransform transform = handTransform(context);
        if (transform == null) {
            return; // no extra pizza image in GUI, hotbar, frames or drops
        }

        PizzaPeelCargo cargo = peel.get(ModDataComponents.PEEL_CARGO);
        if (cargo == null) {
            return;
        }

        ItemStack pizza = cargo.pizza();
        if (pizza.isEmpty() || pizza.is(ModItems.PIZZA_PEEL)) {
            return;
        }

        // Always resolve the *real* carried item so future pizzas with other
        // item models work automatically. NONE prevents the pizza's own hand
        // transformations from being applied on top of the peel transforms.
        TrackingItemStackRenderState child = new TrackingItemStackRenderState();
        resolver.updateForTopItem(
                child, pizza, ItemDisplayContext.NONE, level, owner, seed);
        if (child.isEmpty()) {
            return;
        }

        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(child.getModelIdentity());
        output.appendModelIdentityElement(transform);

        // Both baked peel and cargo layer use the SAME approved hand pose.
        // Cargo local placement is computed from the rotated blade geometry.
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        layer.setTransform(transform);
        layer.setupSpecialModel(CARGO_RENDERER, child);
    }

    private static final class CargoRenderer
            implements SpecialModelRenderer<ItemStackRenderState> {
        @Override
        public void submit(
                @Nullable ItemStackRenderState state, ItemDisplayContext displayContext, PoseStack poseStack,
                SubmitNodeCollector queue, int light, int overlay,
                boolean foil, int outline
        ) {
            if (state == null || state.isEmpty()) {
                return;
            }

            poseStack.pushPose();
            poseStack.translate(CARGO_X, CARGO_Y, CARGO_Z);
            // Real pizza item art lies in XY. Turn its front (+Z) upward (+Y)
            // so it rests horizontally on top of the loaded metal paddle.
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.scale(PIZZA_SCALE, PIZZA_SCALE, PIZZA_DEPTH);
            state.submit(poseStack, queue, light, overlay, outline);
            poseStack.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> consumer) {
            // Renderer extents use the same model-space coordinates as the
            // submitted pizza, not the old center-relative (-0.5) offsets.
            // Include all eight corners of the rotated, scaled child item.
            // Same eight corners as before, without allocating three float[]
            // arrays for each extents query. The geometry is untouched.
            for (int xi = 0; xi < 2; xi++) {
                float x = CARGO_X + (xi == 0 ? -0.24F : 0.24F);
                for (int yi = 0; yi < 2; yi++) {
                    float y = CARGO_Y + (yi == 0 ? -0.05F : 0.05F);
                    for (int zi = 0; zi < 2; zi++) {
                        float z = CARGO_Z + (zi == 0 ? -0.24F : 0.24F);
                        consumer.accept(new Vector3f(x, y, z));
                    }
                }
            }
        }

        @Override
        public @Nullable ItemStackRenderState extractArgument(ItemStack stack) {
            // update() supplies the resolved render-state directly.
            return null;
        }
    }
}
