package dev.italiansdelight;

import net.fabricmc.api.ClientModInitializer;
import dev.italiansdelight.common.registry.ModBlocks;
import dev.italiansdelight.common.registry.ModFluids;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.util.ARGB;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import dev.italiansdelight.client.gui.CheeseVatScreen;
import dev.italiansdelight.client.gui.BrewingBarrelScreen;
import dev.italiansdelight.client.gui.PizzaOvenScreen;
import dev.italiansdelight.client.particle.WhiteBubblePopParticle;
import dev.italiansdelight.client.render.PizzaDivisionOverlay;
import dev.italiansdelight.client.render.PizzaToppingRenderer;
import dev.italiansdelight.client.render.CookedPizzaRenderer;
import dev.italiansdelight.client.render.BarrelFluidRenderer;
import dev.italiansdelight.client.render.CrushingTubFluidRenderer;
import dev.italiansdelight.client.render.FluidCauldronRenderer;
import dev.italiansdelight.client.render.PizzaPeelItemModel;
import dev.italiansdelight.common.registry.ModRegistries;
import dev.italiansdelight.common.registry.ModBoats;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import dev.italiansdelight.common.registry.ModBlockEntities;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import dev.italiansdelight.common.registry.ModMenuTypes;
import dev.italiansdelight.common.registry.ModParticles;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;

import net.minecraft.client.gui.screens.MenuScreens;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;

/**
 * Client-only entrypoint for Italian's Delight.
 * Screens, renderers, and other client-side features are registered here and
 * must never be initialized on a dedicated server.
 */
public class ItaliansDelightClient implements ClientModInitializer {

    // The layer IDs are also the relative paths of the existing entity art:
    // textures/entity/boat/olive.png and textures/entity/chest_boat/olive.png.
    private static final ModelLayerLocation OLIVE_BOAT_LAYER =
        new ModelLayerLocation(ModRegistries.id("boat/olive"), "main");
    private static final ModelLayerLocation OLIVE_CHEST_BOAT_LAYER =
        new ModelLayerLocation(ModRegistries.id("chest_boat/olive"), "main");
    private static final ModelLayerLocation ALMOND_BOAT_LAYER =
        new ModelLayerLocation(ModRegistries.id("boat/almond"), "main");
    private static final ModelLayerLocation ALMOND_CHEST_BOAT_LAYER =
        new ModelLayerLocation(ModRegistries.id("chest_boat/almond"), "main");
    private static final ModelLayerLocation FRUIT_CHERRY_BOAT_LAYER =
        new ModelLayerLocation(ModRegistries.id("boat/fruit_cherry"), "main");
    private static final ModelLayerLocation FRUIT_CHERRY_CHEST_BOAT_LAYER =
        new ModelLayerLocation(ModRegistries.id("chest_boat/fruit_cherry"), "main");


    /**
     * Soft biome variation only for Almond leaves. Keep the original approved
     * green texture; a 30% vanilla foliage influence gives restrained warm
     * savanna foliage and cooler greens in cold biomes rather than turning
     * the six-color art into a dark, fully multiplied oak-style texture.
     */
    private static final BlockColor ALMOND_BIOME_FOLIAGE = (state, level, pos, tintIndex) ->
        level == null || pos == null ? 0xFFFFFFFF : softenAlmondTint(BiomeColors.getAverageFoliageColor(level, pos));

    private static int softenAlmondTint(int biome) {
        int red = (255 * 7 + ((biome >>> 16) & 255) * 3) / 10;
        int green = (255 * 7 + ((biome >>> 8) & 255) * 3) / 10;
        int blue = (255 * 7 + (biome & 255) * 3) / 10;
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    /**
     * Fruit Cherry: vanilla foliage-biome colors blended into the original
     * subdued leaf sprites. Keep the approved sapling completely untinted.
     * A 50% biome contribution is clearer than Almond's 30% soft variation.
     * This is a client-only BlockTintSource: no server-side color code.
     */
    private static final BlockColor FRUIT_CHERRY_BIOME_FOLIAGE = (state, level, pos, tintIndex) ->
        level == null || pos == null ? 0xFFFFFFFF : softenFruitCherryTint(BiomeColors.getAverageFoliageColor(level, pos));

    private static int softenFruitCherryTint(int biome) {
        int red = (255 * 5 + ((biome >>> 16) & 255) * 5) / 10;
        int green = (255 * 5 + ((biome >>> 8) & 255) * 5) / 10;
        int blue = (255 * 5 + (biome & 255) * 5) / 10;
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    /**
     * Loader-specific JEI/Fabric fluid display adapter: one animated atlas
     * sprite is enough for a storage-only Fluid; no liquid block is required.
     */
    private static void registerContainedFluid(
            net.minecraft.world.level.material.Fluid fluid,
            net.minecraft.resources.Identifier stillSprite) {
        FluidRenderHandlerRegistry.INSTANCE.register(fluid, new SimpleFluidRenderHandler(stillSprite, stillSprite));
    }

    @Override
    public void onInitializeClient() {
        // Unlike newer Minecraft, 1.21.11 requires explicit alpha-cutout layers.
        BlockRenderLayerMap.putBlocks(ChunkSectionLayer.CUTOUT,
            ModBlocks.ALMOND_LEAVES,
            ModBlocks.FRUIT_CHERRY_LEAVES,
            ModBlocks.OLIVE_LEAVES,
            ModBlocks.ALMOND_SAPLING,
            ModBlocks.FRUIT_CHERRY_SAPLING,
            ModBlocks.OLIVE_SAPLING,
            ModBlocks.POTTED_ALMOND_SAPLING,
            ModBlocks.POTTED_FRUIT_CHERRY_SAPLING,
            ModBlocks.POTTED_OLIVE_SAPLING,
            ModBlocks.ALMOND_DOOR,
            ModBlocks.ALMOND_TRAPDOOR,
            ModBlocks.FRUIT_CHERRY_DOOR,
            ModBlocks.FRUIT_CHERRY_TRAPDOOR,
            ModBlocks.OLIVE_DOOR,
            ModBlocks.OLIVE_TRAPDOOR,
            ModBlocks.CARDOON,
            ModBlocks.CULTIVATED_CARDOON,
            ModBlocks.POTTED_CARDOON,
            ModBlocks.BASIL,
            ModBlocks.WILD_BASIL,
            ModBlocks.WILD_CHILI,
            ModBlocks.WILD_GRAPE_VINE,
            ModBlocks.WILD_WHITE_GRAPE_VINE,
            ModBlocks.HORIZONTAL_ROPE,
            ModBlocks.STAKED_TOMATOES,
            ModBlocks.GRAPE_STEM,
            ModBlocks.GRAPE_LEAVES,
            ModBlocks.WHITE_GRAPE_STEM,
            ModBlocks.WHITE_GRAPE_LEAVES,
            ModBlocks.BUDDING_CHILI,
            ModBlocks.CHILI_CROP,
            ModBlocks.CHILI_ON_ROPE,
            ModBlocks.CHEESE_HOOK);
        // The authored Rustic oil frames are already under textures/block/fluids.
        FluidRenderHandlerRegistry.INSTANCE.register(ModFluids.OLIVE_OIL_STILL, ModFluids.OLIVE_OIL_FLOWING,
            new SimpleFluidRenderHandler(ModRegistries.id("block/fluids/olive_oil_still"), ModRegistries.id("block/fluids/olive_oil_flow")));
        BlockRenderLayerMap.putFluids(ChunkSectionLayer.TRANSLUCENT, ModFluids.OLIVE_OIL_STILL, ModFluids.OLIVE_OIL_FLOWING);
        FluidRenderHandlerRegistry.INSTANCE.register(ModFluids.APPLE_JUICE_STILL, ModFluids.APPLE_JUICE_FLOWING,
            new SimpleFluidRenderHandler(ModRegistries.id("block/fluids/apple_juice_still"), ModRegistries.id("block/fluids/apple_juice_flow")));
        BlockRenderLayerMap.putFluids(ChunkSectionLayer.TRANSLUCENT, ModFluids.APPLE_JUICE_STILL, ModFluids.APPLE_JUICE_FLOWING);
        // These four fluids do not flow in the world, but JEI and every
        // Fabric fluid ingredient renderer still need an explicit fluid model.
        // Reuse the SAME animated still sprites already used by our Barrel and
        // cauldron, so JEI does not display a missing-texture checkerboard.
        registerContainedFluid(ModFluids.SHEEP_MILK,
            ModRegistries.id("block/fluids/sheep_milk_still"));
        registerContainedFluid(ModFluids.WHEY,
            ModRegistries.id("block/fluids/whey_still"));
        registerContainedFluid(ModFluids.RENNET,
            ModRegistries.id("block/fluids/rennet_still"));
        registerContainedFluid(ModFluids.APPLE_CIDER_VINEGAR,
            ModRegistries.id("block/fluids/booze/cider_still"));
        // The Rustic Golden Apple Juice still sprite is already present.
        // Keep its authored animation and texture; non-placeable fluid for JEI.
        registerContainedFluid(ModFluids.GOLDEN_APPLE_JUICE,
            ModRegistries.id("block/fluids/golden_apple_juice_still"));

        registerContainedFluid(ModFluids.GRAPE_JUICE,
            ModRegistries.id("block/fluids/grape_juice_still"));
        registerContainedFluid(ModFluids.WHITE_GRAPE_JUICE,
            ModRegistries.id("block/fluids/white_grape_juice_still"));
        registerContainedFluid(ModFluids.WINE,
            ModRegistries.id("block/fluids/booze/wine_still"));
        // Every non-world fermentation Fluid used by JEI needs its OWN
        // FluidModel. A GUI atlas entry alone does not register a fluid
        // renderer; without this JEI draws a magenta/black checkerboard.
        registerContainedFluid(ModFluids.CHERRY_JUICE,
            ModRegistries.id("block/fluids/booze/cherry_juice_still"));
        registerContainedFluid(ModFluids.WHITE_WINE,
            ModRegistries.id("block/fluids/booze/white_wine_still"));
        registerContainedFluid(ModFluids.CHERRY_WINE,
            ModRegistries.id("block/fluids/booze/cherry_wine_still"));
        // Honey is a registered storage-only fluid. Its JEI entry was purple/black
        // because, unlike mead, it had no client fluid sprite mapping.
        // Rustic's golden mead sheet is reused for the honey-colored liquid.
        registerContainedFluid(ModFluids.HONEY,
            ModRegistries.id("block/fluids/booze/mead_still"));
        registerContainedFluid(ModFluids.MEAD,
            ModRegistries.id("block/fluids/booze/mead_still"));
        registerContainedFluid(ModFluids.CIDER,
            ModRegistries.id("block/fluids/booze/cider_still"));
        registerContainedFluid(ModFluids.RED_WINE_VINEGAR,
            ModRegistries.id("block/fluids/booze/red_wine_vinegar_still"));
        // Almond and Fruit Cherry react to foliage biome colors independently.
        // Olive, both saplings, and the rest of the orchard art remain untinted.
        ColorProviderRegistry.BLOCK.register(ALMOND_BIOME_FOLIAGE, ModBlocks.ALMOND_LEAVES);
        ColorProviderRegistry.BLOCK.register(FRUIT_CHERRY_BIOME_FOLIAGE, ModBlocks.FRUIT_CHERRY_LEAVES);
        // Rustic's grape-leaf models already tint every oak-leaf face (index 0)
        // but GRAPE_LEAVES is a separate block ID with no inherited color.
        // The vanilla foliage source uses the biome's foliage resolver; if
        // Serene Seasons is installed it replaces that resolver with its
        // seasonal version. Do not directly link optional Serene classes here.
        // Register the FULL biome tint, not the softened orchard-tree palettes.
        ColorProviderRegistry.BLOCK.register((state, level, pos, tintIndex) -> level == null || pos == null ? 0xFFFFFFFF : BiomeColors.getAverageFoliageColor(level, pos),
            ModBlocks.GRAPE_LEAVES, ModBlocks.WHITE_GRAPE_LEAVES);

        EntityModelLayerRegistry.registerModelLayer(
            OLIVE_BOAT_LAYER, BoatModel::createBoatModel);
        EntityModelLayerRegistry.registerModelLayer(
            OLIVE_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
        EntityRenderers.register(ModBoats.OLIVE_BOAT_ENTITY,
            context -> new BoatRenderer(context, OLIVE_BOAT_LAYER));
        EntityRenderers.register(ModBoats.OLIVE_CHEST_BOAT_ENTITY,
            context -> new BoatRenderer(context, OLIVE_CHEST_BOAT_LAYER));
        EntityModelLayerRegistry.registerModelLayer(ALMOND_BOAT_LAYER, BoatModel::createBoatModel);
        EntityModelLayerRegistry.registerModelLayer(ALMOND_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
        EntityRenderers.register(ModBoats.ALMOND_BOAT_ENTITY,
            context -> new BoatRenderer(context, ALMOND_BOAT_LAYER));
        EntityRenderers.register(ModBoats.ALMOND_CHEST_BOAT_ENTITY,
            context -> new BoatRenderer(context, ALMOND_CHEST_BOAT_LAYER));
        EntityModelLayerRegistry.registerModelLayer(FRUIT_CHERRY_BOAT_LAYER, BoatModel::createBoatModel);
        EntityModelLayerRegistry.registerModelLayer(FRUIT_CHERRY_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
        EntityRenderers.register(ModBoats.FRUIT_CHERRY_BOAT_ENTITY,
            context -> new BoatRenderer(context, FRUIT_CHERRY_BOAT_LAYER));
        EntityRenderers.register(ModBoats.FRUIT_CHERRY_CHEST_BOAT_ENTITY,
            context -> new BoatRenderer(context, FRUIT_CHERRY_CHEST_BOAT_LAYER));

        // Wrap ONLY the already-baked peel item model; keep its 3D geometry
        // and all approved transforms. On loaded peels the wrapper appends
        // the exact ItemStack model from the serialized cargo component.
        ModelLoadingPlugin.register(context ->
                context.modifyItemModelAfterBake().register((model, details) ->
                        details.itemId().equals(ModRegistries.id("pizza_peel"))
                                ? new PizzaPeelItemModel(model) : model));

        PizzaDivisionOverlay.register();
        BlockEntityRenderers.register(ModBlockEntities.PIZZA_DOUGH, PizzaToppingRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.COOKED_PIZZA, CookedPizzaRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.BARREL, BarrelFluidRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CRUSHING_TUB, CrushingTubFluidRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.FLUID_CAULDRON, FluidCauldronRenderer::new);
        // Links the server-synchronized MenuType to the client-side screen.
        MenuScreens.register(
            ModMenuTypes.CHEESE_VAT,
            CheeseVatScreen::new
        );

        MenuScreens.register(
            ModMenuTypes.BREWING_BARREL,
            BrewingBarrelScreen::new
        );

        // Dedicated pizza-only screen, no vanilla furnace recipe book.
        MenuScreens.register(
            ModMenuTypes.PIZZA_OVEN,
            PizzaOvenScreen::new
        );

        ParticleFactoryRegistry.getInstance().register(
            ModParticles.WHITE_BUBBLE_POP,
            WhiteBubblePopParticle.Provider::new
        );
    }
}
