package dev.italiansdelight;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import dev.italiansdelight.common.item.PizzaNamedItem;
import dev.italiansdelight.common.item.PizzaPeelItem;
import dev.italiansdelight.common.item.WineBottleItem;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.WritableRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import dev.italiansdelight.common.registry.ModBlocks;
import dev.italiansdelight.common.registry.ModFluids;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.ARGB;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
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

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

import net.minecraft.client.gui.screens.MenuScreens;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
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
    private static final BlockTintSource ALMOND_BIOME_FOLIAGE = new BlockTintSource() {
        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            int biome = BlockTintSources.foliage().colorInWorld(state, level, pos);
            return softenAlmondTint(biome);
        }

        @Override
        public int color(BlockState state) {
            return 0xFFFFFFFF; // Inventory keeps the approved leaf color.
        }
    };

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
    private static final BlockTintSource FRUIT_CHERRY_BIOME_FOLIAGE = new BlockTintSource() {
        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            // Every growth stage uses the SAME canopy biome tint.
            // Stage models render petals and fruit as separate untinted quads.
            int biome = BlockTintSources.foliage().colorInWorld(state, level, pos);
            return softenFruitCherryTint(biome);
        }

        @Override
        public int color(BlockState state) {
            return 0xFFFFFFFF; // Inventory has its consistent untinted base palette.
        }
    };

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
        Material material = new Material(stillSprite);
        FluidRenderingRegistry.register(fluid, new FluidModel.Unbaked(
            material, material, material,
            BlockTintSources.constant(ARGB.opaque(0xFFFFFF))));
    }

    @Override
    public void onInitializeClient() {
        // Fabric 26.4: append custom item lines after the base tooltip.
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (lines.isEmpty()) return;
            if (stack.getItem() instanceof PizzaNamedItem pizza) {
                pizza.appendCustomTooltip(stack, context, lines::add);
            } else if (stack.getItem() instanceof PizzaPeelItem peel) {
                peel.appendCustomTooltip(stack, lines::add);
            } else if (stack.getItem() instanceof WineBottleItem wine) {
                wine.appendCustomTooltip(stack, lines::add);
            }
        });

        // The authored Rustic oil frames are already under textures/block/fluids.
        FluidRenderingRegistry.register(
            ModFluids.OLIVE_OIL_STILL,
            new FluidModel.Unbaked(
                new Material(ModRegistries.id("block/fluids/olive_oil_still")),
                new Material(ModRegistries.id("block/fluids/olive_oil_flow")),
                new Material(ModRegistries.id("block/fluids/olive_oil_overlay")),
                BlockTintSources.constant(ARGB.opaque(0xFFFFFF))
            )
        );
        FluidRenderingRegistry.register(
            ModFluids.APPLE_JUICE_STILL,
            new FluidModel.Unbaked(
                new Material(ModRegistries.id("block/fluids/apple_juice_still")),
                new Material(ModRegistries.id("block/fluids/apple_juice_flow")),
                new Material(ModRegistries.id("block/fluids/apple_juice_overlay")),
                BlockTintSources.constant(ARGB.opaque(0xFFFFFF))
            )
        );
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
        BlockColorRegistry.register(List.of(ALMOND_BIOME_FOLIAGE), ModBlocks.ALMOND_LEAVES);
        BlockColorRegistry.register(List.of(FRUIT_CHERRY_BIOME_FOLIAGE), ModBlocks.FRUIT_CHERRY_LEAVES);
        // Rustic's grape-leaf models already tint every oak-leaf face (index 0)
        // but GRAPE_LEAVES is a separate block ID with no inherited color.
        // The vanilla foliage source uses the biome's foliage resolver; if
        // Serene Seasons is installed it replaces that resolver with its
        // seasonal version. Do not directly link optional Serene classes here.
        // Register the FULL biome tint, not the softened orchard-tree palettes.
        BlockColorRegistry.register(List.of(BlockTintSources.foliage()),
            ModBlocks.GRAPE_LEAVES, ModBlocks.WHITE_GRAPE_LEAVES);

        ModelLayerRegistry.registerModelLayer(
            OLIVE_BOAT_LAYER, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(
            OLIVE_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModBoats.OLIVE_BOAT_ENTITY,
            context -> new BoatRenderer(context, OLIVE_BOAT_LAYER));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModBoats.OLIVE_CHEST_BOAT_ENTITY,
            context -> new BoatRenderer(context, OLIVE_CHEST_BOAT_LAYER));
        ModelLayerRegistry.registerModelLayer(ALMOND_BOAT_LAYER, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(ALMOND_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModBoats.ALMOND_BOAT_ENTITY,
            context -> new BoatRenderer(context, ALMOND_BOAT_LAYER));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModBoats.ALMOND_CHEST_BOAT_ENTITY,
            context -> new BoatRenderer(context, ALMOND_CHEST_BOAT_LAYER));
        ModelLayerRegistry.registerModelLayer(FRUIT_CHERRY_BOAT_LAYER, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(FRUIT_CHERRY_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModBoats.FRUIT_CHERRY_BOAT_ENTITY,
            context -> new BoatRenderer(context, FRUIT_CHERRY_BOAT_LAYER));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModBoats.FRUIT_CHERRY_CHEST_BOAT_ENTITY,
            context -> new BoatRenderer(context, FRUIT_CHERRY_CHEST_BOAT_LAYER));

        // Wrap ONLY the already-baked peel item model; keep its 3D geometry
        // and all approved transforms. On loaded peels the wrapper appends
        // the exact ItemStack model from the serialized cargo component.
        ModelLoadingPlugin.register(context ->
                context.modifyItemModelAfterBake().register((model, details) ->
                        details.itemId().equals(ModRegistries.id("pizza_peel"))
                                ? new PizzaPeelItemModel(model) : model));

        PizzaDivisionOverlay.register();
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlockEntities.PIZZA_DOUGH, PizzaToppingRenderer::new);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlockEntities.COOKED_PIZZA, CookedPizzaRenderer::new);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlockEntities.BARREL, BarrelFluidRenderer::new);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlockEntities.CRUSHING_TUB, CrushingTubFluidRenderer::new);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlockEntities.FLUID_CAULDRON, FluidCauldronRenderer::new);
        // Links the server-synchronized MenuType to the client-side screen.
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, 
            ModMenuTypes.CHEESE_VAT,
            CheeseVatScreen::new
        );

        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, 
            ModMenuTypes.BREWING_BARREL,
            BrewingBarrelScreen::new
        );

        // Dedicated pizza-only screen, no vanilla furnace recipe book.
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, 
            ModMenuTypes.PIZZA_OVEN,
            PizzaOvenScreen::new
        );

        ParticleProviderRegistry.getInstance().register(
            ModParticles.WHITE_BUBBLE_POP,
            WhiteBubblePopParticle.Provider::new
        );
    }
}
