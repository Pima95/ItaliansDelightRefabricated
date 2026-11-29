package dev.italiansdelight.common.worldgen;

import dev.italiansdelight.common.registry.ModRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

/** Registry-only glue; actual tree geometry belongs to its placer classes. */
public final class ModTreePlacers {
    private ModTreePlacers() {}

    public static TrunkPlacerType<OliveTrunkPlacer> OLIVE_TRUNK;

    public static FoliagePlacerType<OliveFoliagePlacer> OLIVE_FOLIAGE;

    public static TrunkPlacerType<AncientOliveTrunkPlacer> ANCIENT_OLIVE_TRUNK;

    public static FoliagePlacerType<AncientOliveFoliagePlacer> ANCIENT_OLIVE_FOLIAGE;

    public static TrunkPlacerType<AlmondTrunkPlacer> ALMOND_TRUNK;

    public static FoliagePlacerType<AlmondFoliagePlacer> ALMOND_FOLIAGE;

    public static TrunkPlacerType<FruitCherryTrunkPlacer> FRUIT_CHERRY_TRUNK;

    public static FoliagePlacerType<FruitCherryFoliagePlacer> FRUIT_CHERRY_FOLIAGE;

    private static <T, V extends T> V registerEntry(RegisterEvent event,
            net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registry,
            net.minecraft.resources.ResourceLocation id, V value) {
        event.register(registry, id, () -> value);
        return value;
    }

    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.TRUNK_PLACER_TYPE)) {
            OLIVE_TRUNK = registerEntry(event, Registries.TRUNK_PLACER_TYPE, ModRegistries.id("olive_trunk_placer"),
                    new TrunkPlacerType<>(OliveTrunkPlacer.CODEC.codec())
                );
            ANCIENT_OLIVE_TRUNK = registerEntry(event, Registries.TRUNK_PLACER_TYPE, ModRegistries.id("ancient_olive_trunk_placer"),
                    new TrunkPlacerType<>(AncientOliveTrunkPlacer.CODEC.codec())
                );
            ALMOND_TRUNK = registerEntry(event, Registries.TRUNK_PLACER_TYPE, ModRegistries.id("almond_trunk_placer"),
                    new TrunkPlacerType<>(AlmondTrunkPlacer.CODEC.codec())
                );
            FRUIT_CHERRY_TRUNK = registerEntry(event, Registries.TRUNK_PLACER_TYPE, ModRegistries.id("fruit_cherry_trunk_placer"),
                    new TrunkPlacerType<>(FruitCherryTrunkPlacer.CODEC.codec())
                );
        }
        if (event.getRegistryKey().equals(Registries.FOLIAGE_PLACER_TYPE)) {
            OLIVE_FOLIAGE = registerEntry(event, Registries.FOLIAGE_PLACER_TYPE, ModRegistries.id("olive_foliage_placer"),
                    new FoliagePlacerType<>(OliveFoliagePlacer.CODEC.codec())
                );
            ANCIENT_OLIVE_FOLIAGE = registerEntry(event, Registries.FOLIAGE_PLACER_TYPE, ModRegistries.id("ancient_olive_foliage_placer"),
                    new FoliagePlacerType<>(AncientOliveFoliagePlacer.CODEC.codec())
                );
            ALMOND_FOLIAGE = registerEntry(event, Registries.FOLIAGE_PLACER_TYPE, ModRegistries.id("almond_foliage_placer"),
                    new FoliagePlacerType<>(AlmondFoliagePlacer.CODEC.codec())
                );
            FRUIT_CHERRY_FOLIAGE = registerEntry(event, Registries.FOLIAGE_PLACER_TYPE, ModRegistries.id("fruit_cherry_foliage_placer"),
                    new FoliagePlacerType<>(FruitCherryFoliagePlacer.CODEC.codec())
                );
        }
    }
}
