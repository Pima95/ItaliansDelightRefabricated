package dev.italiansdelight.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/** GUI sprites use the animated block atlas on Minecraft 1.20.1, not the later GUI atlas. */
final class LegacyFluidGui {
    private LegacyFluidGui() {}
    static void blit(GuiGraphics graphics, ResourceLocation id, int x, int y, int width, int height) {
        var sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(id);
        graphics.blit(x, y, 0, width, height, sprite);
    }
}
