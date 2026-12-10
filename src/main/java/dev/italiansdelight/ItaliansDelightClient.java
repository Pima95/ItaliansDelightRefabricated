package dev.italiansdelight;

import dev.italiansdelight.client.gui.*;
import dev.italiansdelight.client.render.*;
import dev.italiansdelight.client.particle.WhiteBubblePopParticle;
import dev.italiansdelight.common.registry.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.material.Fluid;

public final class ItaliansDelightClient implements ClientModInitializer {
    private static BoatRenderer orchardBoat(EntityRendererProvider.Context ctx, boolean chest, String wood) {
        return new BoatRenderer(ctx, chest) {
            @Override public ResourceLocation getTextureLocation(Boat boat) {
                return ModRegistries.id("textures/entity/" + (chest ? "chest_boat/" : "boat/") + wood + ".png");
            }
        };
    }

    private static void fluid(Fluid fluid, String still, String flow, String overlay) {
        var handler = overlay == null
            ? new SimpleFluidRenderHandler(ModRegistries.id(still), ModRegistries.id(flow))
            : new SimpleFluidRenderHandler(ModRegistries.id(still), ModRegistries.id(flow), ModRegistries.id(overlay));
        FluidRenderHandlerRegistry.INSTANCE.register(fluid, handler);
        if (fluid == ModFluids.OLIVE_OIL_STILL)
            FluidRenderHandlerRegistry.INSTANCE.register(ModFluids.OLIVE_OIL_FLOWING, handler);
        if (fluid == ModFluids.APPLE_JUICE_STILL)
            FluidRenderHandlerRegistry.INSTANCE.register(ModFluids.APPLE_JUICE_FLOWING, handler);
    }

    private static int soften(int color, int weight) {
        int red = (255 * (10-weight) + ((color >>> 16) & 255)*weight)/10;
        int green = (255 * (10-weight) + ((color >>> 8) & 255)*weight)/10;
        int blue = (255 * (10-weight) + (color & 255)*weight)/10;
        return red << 16 | green << 8 | blue;
    }

    private static void colors() {
        ColorProviderRegistry.BLOCK.register((state, level, pos, tint) -> level == null || pos == null ? 0xFFFFFF :
            soften(BiomeColors.getAverageFoliageColor(level,pos), 3), ModBlocks.ALMOND_LEAVES);
        ColorProviderRegistry.BLOCK.register((state, level, pos, tint) -> level == null || pos == null ? 0xFFFFFF :
            soften(BiomeColors.getAverageFoliageColor(level,pos), 5), ModBlocks.FRUIT_CHERRY_LEAVES);
        ColorProviderRegistry.BLOCK.register((state, level, pos, tint) -> level == null || pos == null ? 0xFFFFFF :
            BiomeColors.getAverageFoliageColor(level,pos), ModBlocks.GRAPE_LEAVES, ModBlocks.WHITE_GRAPE_LEAVES);
    }

    // The post-1.21.1 item definitions contain constant potion tints.
    // Backport their exact RGB values to the native ItemColor registry.
    private static void itemColors() {
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0xB07139 : -1, ModItems.APPLE_CIDER_VINEGAR);
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0xD49A2C : -1, ModItems.APPLE_JUICE_BOTTLE);
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0xC98B36 : -1, ModItems.CIDER_BOTTLE);
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0xF2BD54 : -1, ModItems.GOLDEN_APPLE_JUICE_BOTTLE);
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0x813F9C : -1, ModItems.GRAPE_JUICE_BOTTLE);
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0xDBA746 : -1, ModItems.MEAD_BOTTLE);
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0xB7A93D : -1, ModItems.OLIVE_OIL_BOTTLE);
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0xB26447 : -1, ModItems.RED_WINE_VINEGAR_BOTTLE);
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0xDAC59C : -1, ModItems.RENNET);
        ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? 0xD4E59E : -1, ModItems.WHITE_GRAPE_JUICE_BOTTLE);
    }


    private static void fluids() {
        fluid(ModFluids.OLIVE_OIL_STILL, "block/fluids/olive_oil_still", "block/fluids/olive_oil_flow", "block/fluids/olive_oil_overlay");
        fluid(ModFluids.APPLE_JUICE_STILL, "block/fluids/apple_juice_still", "block/fluids/apple_juice_flow", "block/fluids/apple_juice_overlay");
        fluid(ModFluids.SHEEP_MILK, "block/fluids/sheep_milk_still", "block/fluids/sheep_milk_still", null);
        fluid(ModFluids.WHEY, "block/fluids/whey_still", "block/fluids/whey_still", null);
        fluid(ModFluids.RENNET, "block/fluids/rennet_still", "block/fluids/rennet_still", null);
        fluid(ModFluids.APPLE_CIDER_VINEGAR, "block/fluids/booze/cider_still", "block/fluids/booze/cider_still", null);
        fluid(ModFluids.GOLDEN_APPLE_JUICE, "block/fluids/golden_apple_juice_still", "block/fluids/golden_apple_juice_still", null);
        fluid(ModFluids.GRAPE_JUICE, "block/fluids/grape_juice_still", "block/fluids/grape_juice_still", null);
        fluid(ModFluids.WHITE_GRAPE_JUICE, "block/fluids/white_grape_juice_still", "block/fluids/white_grape_juice_still", null);
        fluid(ModFluids.WINE, "block/fluids/booze/wine_still", "block/fluids/booze/wine_still", null);
        fluid(ModFluids.CHERRY_JUICE, "block/fluids/booze/cherry_juice_still", "block/fluids/booze/cherry_juice_still", null);
        fluid(ModFluids.WHITE_WINE, "block/fluids/booze/white_wine_still", "block/fluids/booze/white_wine_still", null);
        fluid(ModFluids.CHERRY_WINE, "block/fluids/booze/cherry_wine_still", "block/fluids/booze/cherry_wine_still", null);
        fluid(ModFluids.HONEY, "block/fluids/booze/mead_still", "block/fluids/booze/mead_still", null);
        fluid(ModFluids.MEAD, "block/fluids/booze/mead_still", "block/fluids/booze/mead_still", null);
        fluid(ModFluids.CIDER, "block/fluids/booze/cider_still", "block/fluids/booze/cider_still", null);
        fluid(ModFluids.RED_WINE_VINEGAR, "block/fluids/booze/red_wine_vinegar_still", "block/fluids/booze/red_wine_vinegar_still", null);
    }


    @Override public void onInitializeClient() {
        fluids();
        colors();
        itemColors();
        EntityRendererRegistry.register(ModBoats.OLIVE_BOAT_ENTITY, ctx -> orchardBoat(ctx, false, "olive"));
        EntityRendererRegistry.register(ModBoats.OLIVE_CHEST_BOAT_ENTITY, ctx -> orchardBoat(ctx, true, "olive"));
        EntityRendererRegistry.register(ModBoats.ALMOND_BOAT_ENTITY, ctx -> orchardBoat(ctx, false, "almond"));
        EntityRendererRegistry.register(ModBoats.ALMOND_CHEST_BOAT_ENTITY, ctx -> orchardBoat(ctx, true, "almond"));
        EntityRendererRegistry.register(ModBoats.FRUIT_CHERRY_BOAT_ENTITY, ctx -> orchardBoat(ctx, false, "fruit_cherry"));
        EntityRendererRegistry.register(ModBoats.FRUIT_CHERRY_CHEST_BOAT_ENTITY, ctx -> orchardBoat(ctx, true, "fruit_cherry"));
        BlockEntityRendererRegistry.register(ModBlockEntities.PIZZA_DOUGH, PizzaToppingRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.COOKED_PIZZA, CookedPizzaRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.BARREL, BarrelFluidRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.CRUSHING_TUB, CrushingTubFluidRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.FLUID_CAULDRON, FluidCauldronRenderer::new);
        MenuScreens.register(ModMenuTypes.CHEESE_VAT, CheeseVatScreen::new);
        MenuScreens.register(ModMenuTypes.BREWING_BARREL, BrewingBarrelScreen::new);
        MenuScreens.register(ModMenuTypes.PIZZA_OVEN, PizzaOvenScreen::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.WHITE_BUBBLE_POP, WhiteBubblePopParticle.Provider::new);
        BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(), ModFluids.OLIVE_OIL_STILL,
            ModFluids.OLIVE_OIL_FLOWING, ModFluids.APPLE_JUICE_STILL, ModFluids.APPLE_JUICE_FLOWING);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(),
            ModBlocks.OLIVE_SAPLING, ModBlocks.ALMOND_SAPLING, ModBlocks.FRUIT_CHERRY_SAPLING,
            ModBlocks.OLIVE_LEAVES, ModBlocks.ALMOND_LEAVES, ModBlocks.FRUIT_CHERRY_LEAVES,
            ModBlocks.GRAPE_LEAVES, ModBlocks.WHITE_GRAPE_LEAVES, ModBlocks.GRAPE_STEM,
            ModBlocks.WHITE_GRAPE_STEM, ModBlocks.BUDDING_CHILI, ModBlocks.CHILI_CROP,
            ModBlocks.CHILI_ON_ROPE, ModBlocks.WILD_GRAPE_VINE, ModBlocks.WILD_WHITE_GRAPE_VINE,
            ModBlocks.BASIL, ModBlocks.WILD_BASIL, ModBlocks.CARDOON, ModBlocks.CULTIVATED_CARDOON,
            ModBlocks.WILD_CHILI, ModBlocks.STAKED_TOMATOES, ModBlocks.OLIVE_DOOR, ModBlocks.ALMOND_DOOR,
            ModBlocks.FRUIT_CHERRY_DOOR, ModBlocks.OLIVE_TRAPDOOR, ModBlocks.ALMOND_TRAPDOOR, ModBlocks.FRUIT_CHERRY_TRAPDOOR);
        net.minecraft.client.renderer.Sheets.addWoodType(ModBlocks.OLIVE_WOOD_TYPE);
        net.minecraft.client.renderer.Sheets.addWoodType(ModBlocks.ALMOND_WOOD_TYPE);
        net.minecraft.client.renderer.Sheets.addWoodType(ModBlocks.FRUIT_CHERRY_WOOD_TYPE);
        PizzaModelProperties.register();
        ModelLoadingPlugin.register(ctx -> ctx.addModels(ModRegistries.id("item/pizza_peel_empty"), ModRegistries.id("item/pizza_peel_loaded")));
        BuiltinItemRendererRegistry.INSTANCE.register(ModItems.PIZZA_PEEL, PizzaPeelItemModel::render);
        PizzaDivisionOverlay.register();
    }
}
