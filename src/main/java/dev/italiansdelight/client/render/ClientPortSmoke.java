package dev.italiansdelight.client.render;

import dev.italiansdelight.ItaliansDelight;
import dev.italiansdelight.common.registry.ModBlocks;
import dev.italiansdelight.common.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.event.TickEvent;

/** Opt-in development smoke test: initial client resources and representative baked models. */
public final class ClientPortSmoke {
    private static int readyTicks;
    private static boolean finished;

    private ClientPortSmoke() {}

    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || finished) return;
        var mc = Minecraft.getInstance();
        // Fresh installations can show accessibility onboarding instead of the title.
        if (mc.getOverlay() != null || mc.screen == null
                || (!(mc.screen instanceof TitleScreen)
                    && !mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen"))) {
            readyTicks = 0;
            return;
        }
        if (++readyTicks < 20) return;
        finished = true;
        var manager = mc.getModelManager();
        var missing = manager.getMissingModel();
        int checked = 0;
        for (Block block : new Block[]{
                ModBlocks.PANETTONE,
                ModBlocks.PANDORO,
                ModBlocks.CIAMBELLONE,
                ModBlocks.POLLO_ALLA_CACCIATORA,
                ModBlocks.POLLO_ALLA_DIAVOLA,
                ModBlocks.FRITTATA_DI_PATATE,
                ModBlocks.FRITTATA_AL_FORMAGGIO,
                ModBlocks.FRITTATA_CON_PANCETTA,
                ModBlocks.LASAGNA,
                ModBlocks.PASTA_AL_FORNO,
                ModBlocks.SALSICCIA_FUNGHI_E_PATATE,
                ModBlocks.TIRAMISU,
                ModBlocks.COLD_CUTS_BOARD,
                ModBlocks.CHEESE_BOARD,
                ModBlocks.MIXED_BOARD,
                ModBlocks.CHRISTMAS_DESSERT_PLATTER,
                ModBlocks.PIZZA_OVEN, ModBlocks.CHEESE_VAT, ModBlocks.CHEESE_HOOK,
                ModBlocks.OAK_CHEESE_AGING_RACK, ModBlocks.BARREL,
                ModBlocks.BREWING_BARREL, ModBlocks.CRUSHING_TUB,
                ModBlocks.OLIVE_LEAVES, ModBlocks.ALMOND_LEAVES,
                ModBlocks.FRUIT_CHERRY_LEAVES, ModBlocks.GRAPE_LEAVES,
                ModBlocks.OLIVE_SIGN, ModBlocks.OLIVE_WALL_SIGN, ModBlocks.OLIVE_HANGING_SIGN, ModBlocks.OLIVE_WALL_HANGING_SIGN,
                ModBlocks.ALMOND_SIGN, ModBlocks.ALMOND_WALL_SIGN, ModBlocks.ALMOND_HANGING_SIGN, ModBlocks.ALMOND_WALL_HANGING_SIGN,
                ModBlocks.FRUIT_CHERRY_SIGN, ModBlocks.FRUIT_CHERRY_WALL_SIGN, ModBlocks.FRUIT_CHERRY_HANGING_SIGN, ModBlocks.FRUIT_CHERRY_WALL_HANGING_SIGN}) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                require(mc.getBlockRenderer().getBlockModel(state) != missing,
                    "Missing baked block model: " + state);
                checked++;
            }
        }
        // A baked model can exist but still render its transparent pixels as black
        // if it falls back to the solid chunk layer. Check every multipart state.
        int cutoutStates = 0;
        for (Block block : new Block[]{
                ModBlocks.OLIVE_SAPLING, ModBlocks.ALMOND_SAPLING, ModBlocks.FRUIT_CHERRY_SAPLING,
                ModBlocks.POTTED_OLIVE_SAPLING, ModBlocks.POTTED_ALMOND_SAPLING, ModBlocks.POTTED_FRUIT_CHERRY_SAPLING,
                ModBlocks.GRAPE_STEM, ModBlocks.WHITE_GRAPE_STEM,
                ModBlocks.GRAPE_LEAVES, ModBlocks.WHITE_GRAPE_LEAVES,
                ModBlocks.CARDOON, ModBlocks.POTTED_CARDOON, ModBlocks.CULTIVATED_CARDOON,
                ModBlocks.BASIL, ModBlocks.WILD_BASIL, ModBlocks.WILD_CHILI,
                ModBlocks.WILD_GRAPE_VINE, ModBlocks.WILD_WHITE_GRAPE_VINE,
                ModBlocks.BUDDING_CHILI, ModBlocks.CHILI_CROP, ModBlocks.CHILI_ON_ROPE,
                ModBlocks.STAKED_TOMATOES, ModBlocks.HORIZONTAL_ROPE,
                ModBlocks.OLIVE_DOOR, ModBlocks.OLIVE_TRAPDOOR,
                ModBlocks.ALMOND_DOOR, ModBlocks.ALMOND_TRAPDOOR,
                ModBlocks.FRUIT_CHERRY_DOOR, ModBlocks.FRUIT_CHERRY_TRAPDOOR}) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                var model = mc.getBlockRenderer().getBlockModel(state);
                require(model != missing, "Missing transparent plant model: " + state);
                var layers = model.getRenderTypes(state, net.minecraft.util.RandomSource.create(42L),
                    net.minecraftforge.client.model.data.ModelData.EMPTY);
                require(layers.contains(net.minecraft.client.renderer.RenderType.cutout())
                    && !layers.contains(net.minecraft.client.renderer.RenderType.solid()),
                    "Plant model must use cutout, not solid: " + state);
                cutoutStates++;
            }
        }
        ItaliansDelight.LOGGER.info("IDR_CUTOUT_SMOKE_PASS states={}", cutoutStates);
        require(manager.getModel(PizzaPeelItemModel.BASE) instanceof PizzaPeelItemModel,
            "Pizza peel custom model not installed");
        require(manager.getModel(PizzaPeelItemModel.LOADED) != missing,
            "Loaded pizza peel model missing");
        for (var item : new net.minecraft.world.item.Item[]{
                ModItems.COOKED_POTATO_SLICE,
                ModItems.RAISINS,
                ModItems.RAGU,
                ModItems.CUSTARD,
                ModItems.BREADCRUMBS,
                ModItems.SAUSAGE,
                ModItems.PASTA_SHEET,
                ModItems.PASTA_ALL_ARRABBIATA,
                ModItems.PASTA_ALLA_SORRENTINA,
                ModItems.PASTA_AI_QUATTRO_FORMAGGI,
                ModItems.PASTA_ALLA_BOSCAIOLA,
                ModItems.PASTA_ALLA_CRUDAIOLA,
                ModItems.PASTA_ALLA_CENERE,
                ModItems.PASTA_WITH_MORTADELLA_AND_RICOTTA,
                ModItems.PASTA_WITH_MUSHROOM_AND_SCAMORZA,
                ModItems.PASTA_WITH_RAGU,
                ModItems.PASTA_ALLA_PUTTANESCA,
                ModItems.PASTA_WITH_SALMON,
                ModItems.PASTA_ALLA_ZOZZONA,
                ModItems.RISOTTO_WITH_PUMPKIN,
                ModItems.RISOTTO_AI_QUATTRO_FORMAGGI,
                ModItems.RISOTTO_WITH_ALMONDS,
                ModItems.RISOTTO_WITH_PANCETTA,
                ModItems.RISOTTO_WITH_RAGU,
                ModItems.RISOTTO_WITH_SALMON,
                ModItems.RISOTTO_WITH_SAUSAGE,
                ModItems.RISOTTO_WITH_MUSHROOMS_AND_SAUSAGE,
                ModItems.RISOTTO_WITH_CHILI_PEPPER,
                ModItems.POLLO_ALLA_CACCIATORA_SERVING,
                ModItems.POLLO_ALLA_DIAVOLA_SERVING,
                ModItems.FRITTATA_DI_PATATE_SLICE,
                ModItems.FRITTATA_AL_FORMAGGIO_SLICE,
                ModItems.FRITTATA_CON_PANCETTA_SLICE,
                ModItems.SPEZZATINO_CON_PATATE,
                ModItems.SALSICCIA_E_PATATE,
                ModItems.CARNE_ALLA_PIZZAIOLA,
                ModItems.MERLUZZO_GRATINATO,
                ModItems.SCAMORZA_ALLA_PIZZAIOLA,
                ModItems.POLPETTE_AL_SUGO,
                ModItems.INVOLTINI_DI_CARNE,
                ModItems.POLPETTE_DI_RICOTTA,
                ModItems.COTOLETTA_ALLA_MILANESE,
                ModItems.COTOLETTA_DI_POLLO,
                ModItems.POLPETTE_FRITTE,
                ModItems.MOZZARELLA_IN_CARROZZA,
                ModItems.POTATO_SALAD,
                ModItems.RICE_SALAD,
                ModItems.BURRATA_SALAD,
                ModItems.BRESAOLA_AND_PARMIGIANO,
                ModItems.MUSHROOM_BRUSCHETTA,
                ModItems.PROSCIUTTO_BRUSCHETTA,
                ModItems.MORTADELLA_SANDWICH,
                ModItems.PROSCIUTTO_SANDWICH,
                ModItems.SPECK_SANDWICH,
                ModItems.SALAME_SANDWICH,
                ModItems.RAW_PANZEROTTO,
                ModItems.FRIED_PANZEROTTO,
                ModItems.BAKED_PANZEROTTO,
                ModItems.RAW_CALZONE,
                ModItems.CALZONE,
                ModItems.RAW_ARANCINO_WITH_RAGU,
                ModItems.ARANCINO_WITH_RAGU,
                ModItems.RAW_ARANCINO_WITH_PROSCIUTTO,
                ModItems.ARANCINO_WITH_PROSCIUTTO,
                ModItems.RAW_TARALLI,
                ModItems.TARALLI,
                ModItems.RAW_GRISSINI,
                ModItems.GRISSINI,
                ModItems.GRISSINI_WITH_PROSCIUTTO,
                ModItems.RAW_LASAGNA,
                ModItems.RAW_PASTA_AL_FORNO,
                ModItems.RAW_CANNELLONI,
                ModItems.LASAGNA_SERVING,
                ModItems.PASTA_AL_FORNO_SERVING,
                ModItems.CANNELLONI,
                ModItems.RAW_CANNOLI_SHELL,
                ModItems.FRIED_CANNOLI_SHELL,
                ModItems.SICILIAN_CANNOLI,
                ModItems.CHERRY_BISCUITS,
                ModItems.PANETTONE_SLICE,
                ModItems.PANDORO_SLICE,
                ModItems.TIRAMISU_SERVING,
                ModItems.CIAMBELLONE_SLICE,
                ModItems.ALMOND_NOUGAT,
                ModItems.CHOCOLATE_ALMONDS,
                ModItems.CARTELLATE,
                ModItems.PETTOLE,
                ModItems.SALSICCIA_FUNGHI_E_PATATE_SERVING,
                ModItems.HOT_CHOCOLATE,
                ModItems.VINCOTTO,
                ModItems.RAW_PIZZA, ModItems.COOKED_PIZZA, ModItems.PIZZA_SLICE,
                ModItems.GRAPE_JUICE_BOTTLE, ModItems.WINE_BOTTLE}) {
            require(mc.getItemRenderer().getModel(new ItemStack(item), null, null, 0) != missing,
                "Missing baked item model: " + item);
        }
        var atlas = manager.getAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS);
        for (String sprite : new String[]{"block/liquid_surface/whey", "block/fluids/whey_still",
                "block/fluids/olive_oil_still", "block/fluids/olive_oil_flow",
                "block/fluids/apple_juice_still", "block/fluids/apple_juice_flow"}) {
            var id = dev.italiansdelight.common.registry.ModRegistries.id(sprite);
            require(atlas.getSprite(id).contents().name().equals(id), "Missing fluid sprite: " + id);
        }
        for (String wood : new String[]{"olive", "almond", "fruit_cherry"}) {
            for (String prefix : new String[]{"entity/signs/", "entity/signs/hanging/"}) {
                var id = dev.italiansdelight.common.registry.ModRegistries.id(prefix + wood);
                var signAtlas = manager.getAtlas(net.minecraft.client.renderer.Sheets.SIGN_SHEET);
                require(signAtlas.getSprite(id).contents().name().equals(id), "Missing sign sprite: " + id);
            }
        }
        // Constant potion overlay tints must match the approved Fabric art;
        // the glass/cork layer must remain untinted.
        var colors = mc.getItemColors();
        require(colors.getColor(new ItemStack(ModItems.APPLE_CIDER_VINEGAR), 0) == 0xB07139
            && colors.getColor(new ItemStack(ModItems.APPLE_CIDER_VINEGAR), 1) == -1, "Missing potion tint: APPLE_CIDER_VINEGAR");
        require(colors.getColor(new ItemStack(ModItems.APPLE_JUICE_BOTTLE), 0) == 0xD49A2C
            && colors.getColor(new ItemStack(ModItems.APPLE_JUICE_BOTTLE), 1) == -1, "Missing potion tint: APPLE_JUICE_BOTTLE");
        require(colors.getColor(new ItemStack(ModItems.CIDER_BOTTLE), 0) == 0xC98B36
            && colors.getColor(new ItemStack(ModItems.CIDER_BOTTLE), 1) == -1, "Missing potion tint: CIDER_BOTTLE");
        require(colors.getColor(new ItemStack(ModItems.GOLDEN_APPLE_JUICE_BOTTLE), 0) == 0xF2BD54
            && colors.getColor(new ItemStack(ModItems.GOLDEN_APPLE_JUICE_BOTTLE), 1) == -1, "Missing potion tint: GOLDEN_APPLE_JUICE_BOTTLE");
        require(colors.getColor(new ItemStack(ModItems.GRAPE_JUICE_BOTTLE), 0) == 0x813F9C
            && colors.getColor(new ItemStack(ModItems.GRAPE_JUICE_BOTTLE), 1) == -1, "Missing potion tint: GRAPE_JUICE_BOTTLE");
        require(colors.getColor(new ItemStack(ModItems.MEAD_BOTTLE), 0) == 0xDBA746
            && colors.getColor(new ItemStack(ModItems.MEAD_BOTTLE), 1) == -1, "Missing potion tint: MEAD_BOTTLE");
        require(colors.getColor(new ItemStack(ModItems.OLIVE_OIL_BOTTLE), 0) == 0xB7A93D
            && colors.getColor(new ItemStack(ModItems.OLIVE_OIL_BOTTLE), 1) == -1, "Missing potion tint: OLIVE_OIL_BOTTLE");
        require(colors.getColor(new ItemStack(ModItems.RED_WINE_VINEGAR_BOTTLE), 0) == 0xB26447
            && colors.getColor(new ItemStack(ModItems.RED_WINE_VINEGAR_BOTTLE), 1) == -1, "Missing potion tint: RED_WINE_VINEGAR_BOTTLE");
        require(colors.getColor(new ItemStack(ModItems.RENNET), 0) == 0xDAC59C
            && colors.getColor(new ItemStack(ModItems.RENNET), 1) == -1, "Missing potion tint: RENNET");
        require(colors.getColor(new ItemStack(ModItems.WHITE_GRAPE_JUICE_BOTTLE), 0) == 0xD4E59E
            && colors.getColor(new ItemStack(ModItems.WHITE_GRAPE_JUICE_BOTTLE), 1) == -1, "Missing potion tint: WHITE_GRAPE_JUICE_BOTTLE");
        ItaliansDelight.LOGGER.info("IDR_POTION_TINT_PASS items=10");
        boolean expectedJei = Boolean.getBoolean("italiansdelight.portClientSmokeJei");
        require(ModList.get().isLoaded("jei") == expectedJei, "Unexpected JEI runtime presence");
        ItaliansDelight.LOGGER.info("IDR_CLIENT_SMOKE_PASS states={} jei={}", checked, expectedJei);
        mc.stop();
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
