package dev.italiansdelight.common.orchard;

import net.minecraftforge.fml.ModList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Optional Serene Seasons bridge for the three orchard trees.
 *
 * <p>With no Serene Seasons installed, the existing growth and harvest
 * mechanics remain unchanged. There are no direct optional-mod references
 * in this class's signatures or static initializers.
 *
 * <p>Fruit fertility is independent of sapling growth. The approved
 * seasonal windows allow the entire normal fruiting cycle; speeds and yields are unchanged.
 */
public final class OrchardSeasonPolicy {
    public enum Fruit { OLIVE, ALMOND, CHERRY }

    // Query the live Forge mod list when the world asks for a season.
    // Avoid freezing the optional integration state during class loading.
    private static boolean sereneSeasonsLoaded() {
        return ModList.get().isLoaded("sereneseasons");
    }

    private OrchardSeasonPolicy() {}

    /**
     * Seasonal foliage model only. Unlike fruit maturity, this also applies
     * to natural inner-canopy and player-placed foliage. 0=green,
     * 1=autumn colors, 2=bare winter twigs.
     */
    public static int foliagePhase(Level level, BlockPos pos, Fruit fruit) {
        if (fruit == Fruit.OLIVE || !sereneSeasonsLoaded()) {
            return 0;
        }
        return SereneSeasonsOrchardBridge.foliagePhase(level, pos, fruit);
    }

    /** User-approved visual calendar, separate from fruiting stage caps. */
    public static int deciduousFoliagePhase(Fruit fruit, String subSeason) {
        if (fruit == Fruit.OLIVE) return 0;
        if (subSeason.endsWith("_WINTER")) return 2;
        if (fruit == Fruit.CHERRY && subSeason.endsWith("_AUTUMN")) return 1;
        // Almond nuts are still harvestable in early/mid autumn.
        if (fruit == Fruit.ALMOND && "LATE_AUTUMN".equals(subSeason)) return 1;
        return 0;
    }

    public static int maxStage(Level level, BlockPos pos, Fruit fruit, int vanillaMax) {
        if (!sereneSeasonsLoaded()) {
            return vanillaMax;
        }
        // The adapter is not loaded/linked without the optional mod.
        return SereneSeasonsOrchardBridge.maxStage(level, pos, fruit, vanillaMax);
    }

    /**
     * Fruit production window, independent of the sapling tags.
     * Each fertile season permits all stages (buds, flowers, unripe, ripe).
     * Outside it, the leaf tick resets the fruit stage and bonemeal/harvest
     * cannot bypass the cap. No intermediate fruit stages outside the window.
     */
    public static int stageCap(Fruit fruit, String subSeason) {
        return switch (fruit) {
            case OLIVE -> subSeason.endsWith("_AUTUMN") ? 4 : 0;
            case ALMOND -> subSeason.endsWith("_SUMMER")
                    || subSeason.endsWith("_AUTUMN") ? 4 : 0;
            case CHERRY -> subSeason.endsWith("_SPRING") ? 5 : 0;
        };
    }
}
