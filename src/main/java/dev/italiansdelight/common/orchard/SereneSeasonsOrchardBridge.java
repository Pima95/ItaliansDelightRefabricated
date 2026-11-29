package dev.italiansdelight.common.orchard;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.init.ModTags;
import sereneseasons.init.ModConfig;

/**
 * This is the ONLY class that imports Serene Seasons APIs.
 *
 * <p>Never access it unless Forge ModList reports sereneseasons installed.
 * Serene Seasons is a compile-only / optional runtime dependency.
 */
final class SereneSeasonsOrchardBridge {
    private SereneSeasonsOrchardBridge() {}

    /**
     * Match Serene Seasons 1.20.1 SeasonalCropGrowthHandler.isGlassAboveBlock:
     * any block in the native greenhouse_glass tag 1..16 blocks above
     * the target is enough. The same test applies to leaf canopy and crops.
     */
    private static boolean hasGreenhouseGlass(Level level, BlockPos pos) {
        for (int height = 1; height <= 16; ++height) {
            if (level.getBlockState(pos.above(height)).is(ModTags.Blocks.GREENHOUSE_GLASS)) {
                return true;
            }
        }
        return false;
    }

    private static boolean usesStandardSeasons(Level level, BlockPos pos) {
        // Exact backport of 26.3 SeasonHelper.usesStandardSeasons:
        // hasSeasons(level) && !usesTropicalSeasons(level, pos).
        // BLACKLISTED_BIOMES is a crop/weather rule, not this orchard API.
        // In particular, temperate beaches/rivers/oceans still follow the
        // main branch's fruit calendar when seasons are enabled.
        return ModConfig.seasons.isDimensionWhitelisted(level.dimension())
            && !SeasonHelper.usesTropicalSeasons(level.getBiome(pos));
    }

    /** Keep autumn/winter foliage visual phases decoupled from fruit stages. */
    static int foliagePhase(Level level, BlockPos pos, OrchardSeasonPolicy.Fruit fruit) {
        // Greenhouse trees remain green: otherwise autumn/winter block models
        // would visually hide ripe fruit that is allowed to grow under glass.
        if (hasGreenhouseGlass(level, pos)) return 0;
        if (!usesStandardSeasons(level, pos)) return 0;
        ISeasonState season = SeasonHelper.getSeasonState(level);
        if (season == null || season.getSubSeason() == null) return 0;
        return OrchardSeasonPolicy.deciduousFoliagePhase(fruit, season.getSubSeason().name());
    }

    static int maxStage(Level level, BlockPos pos, OrchardSeasonPolicy.Fruit fruit,
                        int fallbackMax) {
        // A greenhouse is the ONLY exception to the fruiting calendar:
        // outside, ripe stages remain unavailable outside harvest season.
        if (hasGreenhouseGlass(level, pos)) {
            return fallbackMax;
        }
        // Fruit fertility uses the world's season clock even in tropical
        // biomes: do not accidentally permit year-round olives there.
        // Dimensions explicitly excluded from seasons keep vanilla behavior.
        if (!ModConfig.seasons.isDimensionWhitelisted(level.dimension())) {
            return fallbackMax;
        }

        ISeasonState season = SeasonHelper.getSeasonState(level);
        if (season == null || season.getSubSeason() == null) {
            return fallbackMax;
        }
        return OrchardSeasonPolicy.stageCap(fruit, season.getSubSeason().name());
    }
}
