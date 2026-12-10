package dev.italiansdelight;

import dev.italiansdelight.client.gui.*;
import dev.italiansdelight.client.render.*;
import dev.italiansdelight.client.particle.WhiteBubblePopParticle;
import dev.italiansdelight.common.registry.*;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import dev.italiansdelight.client.render.OrchardBoatRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.*;

@EventBusSubscriber(modid = ItaliansDelight.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ItaliansDelightClient {
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModBoats.OLIVE_BOAT_ENTITY, ctx -> new OrchardBoatRenderer(ctx, false, "olive"));
        event.registerEntityRenderer(ModBoats.OLIVE_CHEST_BOAT_ENTITY, ctx -> new OrchardBoatRenderer(ctx, true, "olive"));
        event.registerEntityRenderer(ModBoats.ALMOND_BOAT_ENTITY, ctx -> new OrchardBoatRenderer(ctx, false, "almond"));
        event.registerEntityRenderer(ModBoats.ALMOND_CHEST_BOAT_ENTITY, ctx -> new OrchardBoatRenderer(ctx, true, "almond"));
        event.registerEntityRenderer(ModBoats.FRUIT_CHERRY_BOAT_ENTITY, ctx -> new OrchardBoatRenderer(ctx, false, "fruit_cherry"));
        event.registerEntityRenderer(ModBoats.FRUIT_CHERRY_CHEST_BOAT_ENTITY, ctx -> new OrchardBoatRenderer(ctx, true, "fruit_cherry"));
        event.registerBlockEntityRenderer(ModBlockEntities.PIZZA_DOUGH, PizzaToppingRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.COOKED_PIZZA, CookedPizzaRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BARREL, BarrelFluidRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CRUSHING_TUB, CrushingTubFluidRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLUID_CAULDRON, FluidCauldronRenderer::new);
    }

    @SubscribeEvent public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.WHITE_BUBBLE_POP, WhiteBubblePopParticle.Provider::new);
    }

    private static int soften(int color, int weight) {
        int red = (255 * (10-weight) + ((color >>> 16) & 255)*weight)/10;
        int green = (255 * (10-weight) + ((color >>> 8) & 255)*weight)/10;
        int blue = (255 * (10-weight) + (color & 255)*weight)/10;
        return red << 16 | green << 8 | blue;
    }

    @SubscribeEvent public static void colors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> level == null || pos == null ? 0xFFFFFF :
            soften(BiomeColors.getAverageFoliageColor(level,pos), 3), ModBlocks.ALMOND_LEAVES);
        event.register((state, level, pos, tint) -> level == null || pos == null ? 0xFFFFFF :
            soften(BiomeColors.getAverageFoliageColor(level,pos), 5), ModBlocks.FRUIT_CHERRY_LEAVES);
        event.register((state, level, pos, tint) -> level == null || pos == null ? 0xFFFFFF :
            BiomeColors.getAverageFoliageColor(level,pos), ModBlocks.GRAPE_LEAVES, ModBlocks.WHITE_GRAPE_LEAVES);
    }

    // The post-1.21.1 item definitions contain constant potion tints.
    // Backport their exact RGB values to the native ItemColor registry.
    @SubscribeEvent public static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> index == 0 ? 0xB07139 : -1, ModItems.APPLE_CIDER_VINEGAR);
        event.register((stack, index) -> index == 0 ? 0xD49A2C : -1, ModItems.APPLE_JUICE_BOTTLE);
        event.register((stack, index) -> index == 0 ? 0xC98B36 : -1, ModItems.CIDER_BOTTLE);
        event.register((stack, index) -> index == 0 ? 0xF2BD54 : -1, ModItems.GOLDEN_APPLE_JUICE_BOTTLE);
        event.register((stack, index) -> index == 0 ? 0x813F9C : -1, ModItems.GRAPE_JUICE_BOTTLE);
        event.register((stack, index) -> index == 0 ? 0xDBA746 : -1, ModItems.MEAD_BOTTLE);
        event.register((stack, index) -> index == 0 ? 0xB7A93D : -1, ModItems.OLIVE_OIL_BOTTLE);
        event.register((stack, index) -> index == 0 ? 0xB26447 : -1, ModItems.RED_WINE_VINEGAR_BOTTLE);
        event.register((stack, index) -> index == 0 ? 0xDAC59C : -1, ModItems.RENNET);
        event.register((stack, index) -> index == 0 ? 0xD4E59E : -1, ModItems.WHITE_GRAPE_JUICE_BOTTLE);
    }

    @SubscribeEvent public static void additionalModels(ModelEvent.RegisterAdditional event) {
        event.register(PizzaPeelItemModel.LOADED);
    }

    @SubscribeEvent public static void bakedModels(ModelEvent.ModifyBakingResult event) {
        event.getModels().computeIfPresent(PizzaPeelItemModel.BASE, (id, model) -> new PizzaPeelItemModel(model));
    }

    @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.CHEESE_VAT, CheeseVatScreen::new);
            MenuScreens.register(ModMenuTypes.BREWING_BARREL, BrewingBarrelScreen::new);
            MenuScreens.register(ModMenuTypes.PIZZA_OVEN, PizzaOvenScreen::new);
            ItemBlockRenderTypes.setRenderLayer(ModFluids.OLIVE_OIL_STILL, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModFluids.OLIVE_OIL_FLOWING, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModFluids.APPLE_JUICE_STILL, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModFluids.APPLE_JUICE_FLOWING, RenderType.translucent());
            net.minecraft.client.renderer.Sheets.addWoodType(ModBlocks.OLIVE_WOOD_TYPE);
            net.minecraft.client.renderer.Sheets.addWoodType(ModBlocks.ALMOND_WOOD_TYPE);
            net.minecraft.client.renderer.Sheets.addWoodType(ModBlocks.FRUIT_CHERRY_WOOD_TYPE);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.PANETTONE, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.PANDORO, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CIAMBELLONE, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.POLLO_ALLA_CACCIATORA, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.POLLO_ALLA_DIAVOLA, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FRITTATA_DI_PATATE, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FRITTATA_AL_FORMAGGIO, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FRITTATA_CON_PANCETTA, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.LASAGNA, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.PASTA_AL_FORNO, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SALSICCIA_FUNGHI_E_PATATE, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.TIRAMISU, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.COLD_CUTS_BOARD, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CHEESE_BOARD, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.MIXED_BOARD, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CHRISTMAS_DESSERT_PLATTER, RenderType.cutout());
            PizzaDivisionOverlay.register();
            if (Boolean.getBoolean("italiansdelight.portClientSmoke")) {
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(ClientPortSmoke::tick);
            }
        });
    }
}
