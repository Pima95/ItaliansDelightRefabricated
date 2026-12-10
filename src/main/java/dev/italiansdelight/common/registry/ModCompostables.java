package dev.italiansdelight.common.registry;

import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;

/** Preserve the original composting probabilities with the 1.21.1 Fabric registry. */
public final class ModCompostables {
    private ModCompostables() {}
    public static void register() {
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.OLIVE_SAPLING.asItem(), 0.3f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.ALMOND_SAPLING.asItem(), 0.3f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.FRUIT_CHERRY_SAPLING.asItem(), 0.3f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.OLIVE_LEAVES.asItem(), 0.3f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.ALMOND_LEAVES.asItem(), 0.3f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.FRUIT_CHERRY_LEAVES.asItem(), 0.3f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.APPLE_SEEDS, 0.3f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.OLIVES, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.OLIVE_SEED, 0.3f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.OLIVE_PITTED, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.OLIVE_PATE, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.BRUSCHETTA, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.OLIVE_BRUSCHETTA, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.ALMONDS, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.CHOPPED_ALMONDS, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.ALMOND_PESTO, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.BASIL_PESTO, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.ALMOND_CAKE.asItem(), 0.85f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.ALMOND_CAKE_SLICE, 0.85f);
        CompostingChanceRegistry.INSTANCE.add(ModItems.CHERRIES, 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.BASIL.asItem(), 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.WILD_BASIL.asItem(), 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.CARDOON.asItem(), 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.CULTIVATED_CARDOON.asItem(), 0.65f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.OLIVE_CRATE.asItem(), 0.85f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.ALMOND_CRATE.asItem(), 0.85f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.CHERRY_CRATE.asItem(), 0.85f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.BASIL_CRATE.asItem(), 0.85f);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.CARDOON_CRATE.asItem(), 0.85f);
    }
}
