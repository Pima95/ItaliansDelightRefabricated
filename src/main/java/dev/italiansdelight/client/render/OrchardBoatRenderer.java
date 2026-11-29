package dev.italiansdelight.client.render;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;

/** Use Forge's native model hook while preserving each orchard wood texture. */
public final class OrchardBoatRenderer extends BoatRenderer {
    private final ResourceLocation texture;

    public OrchardBoatRenderer(EntityRendererProvider.Context context, boolean chest, String wood) {
        super(context, chest);
        texture = new ResourceLocation("italiansdelight", "textures/entity/" + (chest ? "chest_boat/" : "boat/") + wood + ".png");
    }

    @Override public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(Boat boat) {
        return Pair.of(texture, super.getModelWithLocation(boat).getSecond());
    }

    @Override public ResourceLocation getTextureLocation(Boat boat) { return texture; }
}
