package dev.italiansdelight.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.italiansdelight.ItaliansDelight;
import dev.italiansdelight.common.block.AlmondLeavesBlock;
import dev.italiansdelight.common.block.OliveLeavesBlock;
import dev.italiansdelight.common.orchard.OrchardFruitingCycle;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import dev.italiansdelight.common.block.FruitCherryLeavesBlock;
import dev.italiansdelight.common.orchard.OrchardSeasonPolicy;
import dev.italiansdelight.common.orchard.OrchardSeasonPolicy.Fruit;
import dev.italiansdelight.common.registry.ModBlocks;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.init.ModConfig;
import sereneseasons.init.ModTags;
import sereneseasons.season.SeasonHandler;

/** Development-only optional integration checks; loaded only with Serene Seasons installed. */
final class SeasonPortChecks {
    private SeasonPortChecks() {}

    // Independent fixtures for the user's corrected fruit calendar, spring through winter.
    private static final String[] PERIODS = {
        "EARLY_SPRING", "MID_SPRING", "LATE_SPRING",
        "EARLY_SUMMER", "MID_SUMMER", "LATE_SUMMER",
        "EARLY_AUTUMN", "MID_AUTUMN", "LATE_AUTUMN",
        "EARLY_WINTER", "MID_WINTER", "LATE_WINTER"
    };
    private static final int[] OLIVE = {0,0,0,0,0,0,4,4,4,0,0,0};
    private static final int[] ALMOND = {0,0,0,4,4,4,4,4,4,0,0,0};
    private static final int[] CHERRY = {5,5,5,0,0,0,0,0,0,0,0,0};
    private static final int[] ALMOND_VISUAL = {0,0,0,0,0,0,0,0,1,2,2,2};
    private static final int[] CHERRY_VISUAL = {0,0,0,0,0,0,1,1,1,2,2,2};

    static void run(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.assertTrue(Blocks.GLASS.defaultBlockState().is(ModTags.Blocks.GREENHOUSE_GLASS),
            "Vanilla glass must resolve through the native greenhouse tag");

        var saved = SeasonHandler.getSeasonSavedData(level);
        int originalTicks = saved.seasonCycleTicks;
        var originalState = level.getBlockState(pos);
        var originalDimensions = ModConfig.seasons.whitelistedDimensions;
        // The entire cycle is synchronous in one test invocation; restore
        // the exact original world season/config/block even on assertion failure.
        try {
            // Main's standard-season predicate does not exclude the old
            // crop/weather blacklist (e.g. deep ocean). Test the real biome
            // rather than rewriting the world to conceal this regression.
            ModConfig.seasons.whitelistedDimensions = List.of(level.dimension().location().toString());
            var biome = level.getBiome(pos);
            helper.assertTrue(ModConfig.seasons.isDimensionWhitelisted(level.dimension()),
                "Season test requires enabled season clock");
            // Fruit fertility now uses the world season in every biome.
            // Foliage intentionally remains green in tropical biomes.
            boolean tropical = SeasonHelper.usesTropicalSeasons(biome);
            ItaliansDelight.LOGGER.info("IDR_SEASON_BIOME {} blacklisted={}",
                biome.unwrapKey(), biome.is(ModTags.Biomes.BLACKLISTED_BIOMES));
            for (int i = 0; i < PERIODS.length; i++) {
                setSeason(helper, PERIODS[i]);
                assertStage(helper, pos, Fruit.OLIVE, 4, OLIVE[i], 0);
                helper.assertTrue(OrchardSeasonPolicy.deciduousFoliagePhase(Fruit.ALMOND, PERIODS[i]) == ALMOND_VISUAL[i]
                    && OrchardSeasonPolicy.deciduousFoliagePhase(Fruit.CHERRY, PERIODS[i]) == CHERRY_VISUAL[i],
                    "Incorrect temperate foliage calendar for " + PERIODS[i]);
                assertStage(helper, pos, Fruit.ALMOND, 4, ALMOND[i], tropical ? 0 : ALMOND_VISUAL[i]);
                assertStage(helper, pos, Fruit.CHERRY, 5, CHERRY[i], tropical ? 0 : CHERRY_VISUAL[i]);
                verifyFruitGrowth(helper, pos, Fruit.OLIVE, ModBlocks.OLIVE_LEAVES, OliveLeavesBlock.STAGE, 4, OLIVE[i] > 0);
                verifyFruitGrowth(helper, pos, Fruit.ALMOND, ModBlocks.ALMOND_LEAVES, AlmondLeavesBlock.STAGE, 4, ALMOND[i] > 0);
                verifyFruitGrowth(helper, pos, Fruit.CHERRY, ModBlocks.FRUIT_CHERRY_LEAVES, FruitCherryLeavesBlock.STAGE, 5, CHERRY[i] > 0);
            }
            // In winter an actual leaf random tick must change the stored
            // seasonal model even on hand-placed foliage.
            setSeason(helper, "MID_WINTER");
            verifyLeafVisuals(helper, pos, tropical ? 0 : 2, tropical ? 0 : 2);
            setSeason(helper, "LATE_AUTUMN");
            verifyLeafVisuals(helper, pos, tropical ? 0 : 1, tropical ? 0 : 1);
            setSeason(helper, "MID_SUMMER");
            verifyLeafVisuals(helper, pos, 0, 0);
            setSeason(helper, "MID_WINTER");

            // Check the precise approved greenhouse scan boundaries.
            for (int height : new int[]{1, 16, 17}) {
                BlockPos roof = pos.above(height);
                var previous = level.getBlockState(roof);
                try {
                    level.setBlock(roof, Blocks.GLASS.defaultBlockState(), Block.UPDATE_CLIENTS);
                    boolean protectedByGlass = height <= 16;
                    assertStage(helper, pos, Fruit.OLIVE, 4, protectedByGlass ? 4 : 0, 0);
                    assertStage(helper, pos, Fruit.ALMOND, 4, protectedByGlass ? 4 : 0,
                        protectedByGlass || tropical ? 0 : 2);
                    assertStage(helper, pos, Fruit.CHERRY, 5, protectedByGlass ? 5 : 0,
                        protectedByGlass || tropical ? 0 : 2);
                    if (protectedByGlass) verifyLeafVisuals(helper, pos, 0, 0);
                } finally {
                    level.setBlock(roof, previous, Block.UPDATE_CLIENTS);
                }
            }

            // Removing the dimension from the whitelist must restore the
            // original year-round behavior, without editing any config file.
            ModConfig.seasons.whitelistedDimensions = List.of();
            assertStage(helper, pos, Fruit.OLIVE, 4, 4, 0);
            assertStage(helper, pos, Fruit.ALMOND, 4, 4, 0);
            assertStage(helper, pos, Fruit.CHERRY, 5, 5, 0);
            ModConfig.seasons.whitelistedDimensions = originalDimensions;

            // Check the real datapack tags read by Serene Seasons.
            assertTag(helper, ModBlocks.BASIL, "spring_crops", true);
            assertTag(helper, ModBlocks.BASIL, "summer_crops", true);
            assertTag(helper, ModBlocks.BASIL, "autumn_crops", false);
            assertTag(helper, ModBlocks.CULTIVATED_CARDOON, "spring_crops", true);
            assertTag(helper, ModBlocks.CULTIVATED_CARDOON, "summer_crops", true);
            assertTag(helper, ModBlocks.CULTIVATED_CARDOON, "autumn_crops", true);
            assertTag(helper, ModBlocks.ALMOND_SAPLING, "spring_crops", true);
            assertTag(helper, ModBlocks.ALMOND_SAPLING, "autumn_crops", true);
            assertTag(helper, ModBlocks.FRUIT_CHERRY_SAPLING, "spring_crops", true);
            assertTag(helper, ModBlocks.OLIVE_SAPLING, "year_round_crops", true);
            // The native 1.20.1 season tags include year_round_crops.
            // Verify the exact existing main calendar for plants and items.
            assertPlantCalendar(helper, ModBlocks.BASIL, true, true, false, false);
            assertPlantCalendar(helper, ModBlocks.CULTIVATED_CARDOON, true, true, true, false);
            assertPlantCalendar(helper, ModBlocks.ALMOND_SAPLING, true, false, true, false);
            assertPlantCalendar(helper, ModBlocks.FRUIT_CHERRY_SAPLING, true, false, false, false);
            assertPlantCalendar(helper, ModBlocks.OLIVE_SAPLING, true, true, true, true);
            // New grape/chili tags are intentionally absent in main 1.2.0.
            for (var seed : new net.minecraft.world.item.Item[]{ModBlocks.GRAPE_SEEDS,
                    ModBlocks.WHITE_GRAPE_SEEDS, ModBlocks.CHILI_PEPPER_SEEDS}) {
                assertSeedCalendar(helper, seed, false, false, false, false);
            }
            for (Block block : new Block[]{ModBlocks.BASIL, ModBlocks.CULTIVATED_CARDOON,
                    ModBlocks.OLIVE_SAPLING, ModBlocks.ALMOND_SAPLING, ModBlocks.FRUIT_CHERRY_SAPLING})
                assertTag(helper, block, "unbreakable_infertile_crops", true);
        } finally {
            ModConfig.seasons.whitelistedDimensions = originalDimensions;
            saved.seasonCycleTicks = originalTicks;
            saved.setDirty();
            SeasonHandler.sendSeasonUpdate(level);
            level.setBlock(pos, originalState, Block.UPDATE_CLIENTS);
        }
        ItaliansDelight.LOGGER.info("IDR_SEASON_PROFILE_PASS installed=true periods=12 greenhouse=1,16,17");
    }

    private static void setSeason(GameTestHelper helper, String name) {
        var level = helper.getLevel();
        try {
            int result = level.getServer().getCommands().getDispatcher().execute(
                "season set " + name.toLowerCase(Locale.ROOT),
                level.getServer().createCommandSourceStack().withLevel(level).withPermission(4));
            helper.assertTrue(result == 1, "Serene Seasons command failed for " + name);
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException("Native season command unavailable", e);
        }
        helper.assertTrue(SeasonHelper.getSeasonState(level).getSubSeason() == Season.SubSeason.valueOf(name),
            "Serene Seasons did not enter " + name);
    }

    private static void assertStage(GameTestHelper helper, BlockPos pos, Fruit fruit,
                                    int ripe, int expected, int visual) {
        var level = helper.getLevel();
        helper.assertTrue(OrchardSeasonPolicy.maxStage(level, pos, fruit, ripe) == expected,
            "Incorrect seasonal fruit cap for " + fruit + " in " + SeasonHelper.getSeasonState(level).getSubSeason());
        helper.assertTrue(OrchardSeasonPolicy.foliagePhase(level, pos, fruit) == visual,
            "Incorrect foliage phase for " + fruit);
    }

    /** Exercise real natural leaves, not only the calendar helper. */
    private static void verifyFruitGrowth(GameTestHelper helper, BlockPos origin, Fruit fruit,
            Block block, IntegerProperty stage, int ripe, boolean fertile) {
        var level = helper.getLevel();
        BlockPos pos = null;
        // The rotating fruiting selection is unchanged; choose an eligible,
        // exposed leaf position deterministically so the test is not random.
        for (int x = -2; x <= 2 && pos == null; x++) {
            for (int z = -2; z <= 2 && pos == null; z++) {
                BlockPos candidate = origin.offset(x, 3, z);
                if (level.getBlockState(candidate).isAir()
                        && level.getBlockState(candidate.above()).isAir()
                        && OrchardFruitingCycle.isSelected(level, candidate, fruit)) {
                    boolean glass = false;
                    for (int h = 1; h <= 16; h++)
                        glass |= level.getBlockState(candidate.above(h)).is(ModTags.Blocks.GREENHOUSE_GLASS);
                    if (!glass) pos = candidate;
                }
            }
        }
        helper.assertTrue(pos != null, "No exposed natural leaf fixture for " + fruit);
        var previous = level.getBlockState(pos);
        try {
            var leaf = block.defaultBlockState()
                    .setValue(LeavesBlock.PERSISTENT, false)
                    .setValue(LeavesBlock.DISTANCE, 1)
                    .setValue(stage, 0);
            level.setBlock(pos, leaf, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            var bonemeal = (BonemealableBlock) block;
            helper.assertTrue(bonemeal.isValidBonemealTarget(level, pos, leaf, false) == fertile,
                    "Wrong fruit bonemeal eligibility for " + fruit);
            for (int step = 0; step < ripe; step++)
                bonemeal.performBonemeal(level, level.getRandom(), pos, level.getBlockState(pos));
            helper.assertTrue(level.getBlockState(pos).getValue(stage) == (fertile ? ripe : 0),
                    "Real fruit growth outside approved season or failed to ripen: " + fruit);
            if (!fertile) {
                // A previously ripe leaf must lose stale fruit on its next
                // actual random tick after a season change.
                level.setBlock(pos, leaf.setValue(stage, ripe),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                level.getBlockState(pos).randomTick(level, pos, level.getRandom());
                helper.assertTrue(level.getBlockState(pos).getValue(stage) == 0,
                        "Stale ripe fruit survived outside season: " + fruit);
            }
        } finally {
            level.setBlock(pos, previous, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static void verifyLeafVisuals(GameTestHelper helper, BlockPos pos, int almond, int cherry) {
        var level = helper.getLevel();
        var a = ModBlocks.ALMOND_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        level.setBlock(pos, a, Block.UPDATE_CLIENTS);
        a.randomTick(level, pos, level.getRandom());
        helper.assertTrue(level.getBlockState(pos).getValue(AlmondLeavesBlock.SEASONAL_VISUAL) == almond,
            "Almond leaf tick failed to apply seasonal visual");
        var c = ModBlocks.FRUIT_CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        level.setBlock(pos, c, Block.UPDATE_CLIENTS);
        c.randomTick(level, pos, level.getRandom());
        helper.assertTrue(level.getBlockState(pos).getValue(FruitCherryLeavesBlock.SEASONAL_VISUAL) == cherry,
            "Cherry leaf tick failed to apply seasonal visual");
    }

    private static void assertPlantCalendar(GameTestHelper helper, Block block,
            boolean spring, boolean summer, boolean autumn, boolean winter) {
        assertTag(helper, block, "spring_crops", spring);
        assertTag(helper, block, "summer_crops", summer);
        assertTag(helper, block, "autumn_crops", autumn);
        assertTag(helper, block, "winter_crops", winter);
        assertSeedCalendar(helper, block.asItem(), spring, summer, autumn, winter);
    }

    private static void assertSeedCalendar(GameTestHelper helper, net.minecraft.world.item.Item item,
            boolean spring, boolean summer, boolean autumn, boolean winter) {
        var stack = new net.minecraft.world.item.ItemStack(item);
        helper.assertTrue(stack.is(ModTags.Items.SPRING_CROPS) == spring
            && stack.is(ModTags.Items.SUMMER_CROPS) == summer
            && stack.is(ModTags.Items.AUTUMN_CROPS) == autumn
            && stack.is(ModTags.Items.WINTER_CROPS) == winter,
            "Incorrect native seed fertility calendar for " + item);
    }

    private static void assertTag(GameTestHelper helper, Block block, String name, boolean expected) {
        var tag = TagKey.create(Registries.BLOCK, new ResourceLocation("sereneseasons", name));
        helper.assertTrue(block.defaultBlockState().is(tag) == expected,
            "Unexpected Serene Seasons fertility tag " + name + " for " + block);
    }
}
