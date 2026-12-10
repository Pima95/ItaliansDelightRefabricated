package dev.italiansdelight.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Local replacement for FDR's newer in_order feature, absent on 1.21.11. */
public final class OrderedFeatures extends Feature<OrderedFeatures.Config> {
    public OrderedFeatures() {
        super(Config.CODEC);
    }

    @Override public boolean place(FeaturePlaceContext<Config> context) {
        boolean placed = false;
        for (Holder<PlacedFeature> feature : context.config().features()) {
            placed |= feature.value().place(context.level(), context.chunkGenerator(),
                context.random(), context.origin());
        }
        return placed;
    }

    public record Config(List<Holder<PlacedFeature>> features) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(PlacedFeature.CODEC.listOf().fieldOf("features")
                .forGetter(Config::features)).apply(instance, Config::new));

        public Config {
            features = List.copyOf(features);
        }

        @Override public Stream<ConfiguredFeature<?, ?>> getFeatures() {
            return features.stream().flatMap(feature -> feature.value().getFeatures());
        }
    }
}
