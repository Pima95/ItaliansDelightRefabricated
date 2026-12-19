package dev.italiansdelight.common.registry;

import dev.italiansdelight.common.fluid.OliveOilFluid;
import dev.italiansdelight.common.fluid.AppleJuiceFluid;
import dev.italiansdelight.common.fluid.ContainedFluid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;

public final class ModFluids {
    private ModFluids() {}

    // Preserve all stable resource IDs: only registry insertion order changes.
    // JEI 'Original' ordering for built-in fluid ingredients follows this order.

    // 1. Animal-derived liquids: milk, whey, rennet and bee honey.
    public static final ResourceKey<Fluid> SHEEP_MILK_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("sheep_milk"));
    public static final Fluid SHEEP_MILK = Registry.register(
        BuiltInRegistries.FLUID, SHEEP_MILK_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("sheep_milk_bucket"))));

    public static final ResourceKey<Fluid> WHEY_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("whey"));
    public static final Fluid WHEY = Registry.register(
        BuiltInRegistries.FLUID, WHEY_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("whey_bucket"))));

    public static final ResourceKey<Fluid> RENNET_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("rennet"));
    public static final Fluid RENNET = Registry.register(
        BuiltInRegistries.FLUID, RENNET_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("rennet_bucket"))));

    public static final ResourceKey<Fluid> HONEY_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("honey"));
    public static final Fluid HONEY = Registry.register(
        BuiltInRegistries.FLUID, HONEY_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("honey_bucket"))));


    // 2. Crushing Tub products and non-fermented vegetable liquids.
    public static final ResourceKey<Fluid> OLIVE_OIL_STILL_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("olive_oil"));
    public static final FlowingFluid OLIVE_OIL_STILL =
        Registry.register(BuiltInRegistries.FLUID, OLIVE_OIL_STILL_KEY, new OliveOilFluid());

    public static final ResourceKey<Fluid> OLIVE_OIL_FLOWING_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("flowing_olive_oil"));
    public static final FlowingFluid OLIVE_OIL_FLOWING =
        OLIVE_OIL_STILL;

    public static final ResourceKey<Fluid> APPLE_JUICE_STILL_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("apple_juice"));
    public static final FlowingFluid APPLE_JUICE_STILL =
        Registry.register(BuiltInRegistries.FLUID, APPLE_JUICE_STILL_KEY, new AppleJuiceFluid());

    public static final ResourceKey<Fluid> APPLE_JUICE_FLOWING_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("flowing_apple_juice"));
    public static final FlowingFluid APPLE_JUICE_FLOWING =
        APPLE_JUICE_STILL;

    public static final ResourceKey<Fluid> GOLDEN_APPLE_JUICE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("golden_apple_juice"));
    public static final Fluid GOLDEN_APPLE_JUICE = Registry.register(
        BuiltInRegistries.FLUID, GOLDEN_APPLE_JUICE_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("golden_apple_juice_bucket"))));

    public static final ResourceKey<Fluid> GRAPE_JUICE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("grape_juice"));
    public static final Fluid GRAPE_JUICE = Registry.register(
        BuiltInRegistries.FLUID, GRAPE_JUICE_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("grape_juice_bucket"))));

    public static final ResourceKey<Fluid> WHITE_GRAPE_JUICE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("white_grape_juice"));
    public static final Fluid WHITE_GRAPE_JUICE = Registry.register(
        BuiltInRegistries.FLUID, WHITE_GRAPE_JUICE_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("white_grape_juice_bucket"))));

    public static final ResourceKey<Fluid> CHERRY_JUICE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("cherry_juice"));
    public static final Fluid CHERRY_JUICE = Registry.register(
        BuiltInRegistries.FLUID, CHERRY_JUICE_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("cherry_juice_bucket"))));


    // 3. Wines, fermented drinks, then wine/cider vinegars.
    public static final ResourceKey<Fluid> WINE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("wine"));
    public static final Fluid WINE = Registry.register(
        BuiltInRegistries.FLUID, WINE_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("wine_bucket"))));

    public static final ResourceKey<Fluid> WHITE_WINE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("white_wine"));
    public static final Fluid WHITE_WINE = Registry.register(
        BuiltInRegistries.FLUID, WHITE_WINE_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("white_wine_bucket"))));

    public static final ResourceKey<Fluid> CHERRY_WINE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("cherry_wine"));
    public static final Fluid CHERRY_WINE = Registry.register(
        BuiltInRegistries.FLUID, CHERRY_WINE_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("cherry_wine_bucket"))));

    public static final ResourceKey<Fluid> MEAD_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("mead"));
    public static final Fluid MEAD = Registry.register(
        BuiltInRegistries.FLUID, MEAD_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("mead_bucket"))));

    public static final ResourceKey<Fluid> CIDER_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("cider"));
    public static final Fluid CIDER = Registry.register(
        BuiltInRegistries.FLUID, CIDER_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("cider_bucket"))));

    public static final ResourceKey<Fluid> APPLE_CIDER_VINEGAR_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("apple_cider_vinegar"));
    public static final Fluid APPLE_CIDER_VINEGAR = Registry.register(
        BuiltInRegistries.FLUID, APPLE_CIDER_VINEGAR_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("apple_cider_vinegar_bucket"))));

    public static final ResourceKey<Fluid> RED_WINE_VINEGAR_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("red_wine_vinegar"));
    public static final Fluid RED_WINE_VINEGAR = Registry.register(
        BuiltInRegistries.FLUID, RED_WINE_VINEGAR_KEY,
        new ContainedFluid(ResourceKey.create(Registries.ITEM, ModRegistries.id("red_wine_vinegar_bucket"))));

    public static void register() {}
}
