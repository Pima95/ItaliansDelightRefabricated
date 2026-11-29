package dev.italiansdelight.common.registry;

import dev.italiansdelight.common.fluid.OliveOilFluid;
import dev.italiansdelight.common.fluid.AppleJuiceFluid;
import dev.italiansdelight.common.fluid.ContainedFluid;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.resources.ResourceLocation;
import java.util.function.Consumer;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.fluids.FluidType;
import java.util.LinkedHashMap;
import java.util.Map;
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
    public static Fluid SHEEP_MILK;

    public static final ResourceKey<Fluid> WHEY_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("whey"));
    public static Fluid WHEY;

    public static final ResourceKey<Fluid> RENNET_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("rennet"));
    public static Fluid RENNET;

    public static final ResourceKey<Fluid> HONEY_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("honey"));
    public static Fluid HONEY;


    // 2. Crushing Tub products and non-fermented vegetable liquids.
    public static final ResourceKey<Fluid> OLIVE_OIL_STILL_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("olive_oil"));
    public static FlowingFluid OLIVE_OIL_STILL;

    public static final ResourceKey<Fluid> OLIVE_OIL_FLOWING_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("flowing_olive_oil"));
    public static FlowingFluid OLIVE_OIL_FLOWING;

    public static final ResourceKey<Fluid> APPLE_JUICE_STILL_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("apple_juice"));
    public static FlowingFluid APPLE_JUICE_STILL;

    public static final ResourceKey<Fluid> APPLE_JUICE_FLOWING_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("flowing_apple_juice"));
    public static FlowingFluid APPLE_JUICE_FLOWING;

    public static final ResourceKey<Fluid> GOLDEN_APPLE_JUICE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("golden_apple_juice"));
    public static Fluid GOLDEN_APPLE_JUICE;

    public static final ResourceKey<Fluid> GRAPE_JUICE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("grape_juice"));
    public static Fluid GRAPE_JUICE;

    public static final ResourceKey<Fluid> WHITE_GRAPE_JUICE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("white_grape_juice"));
    public static Fluid WHITE_GRAPE_JUICE;

    public static final ResourceKey<Fluid> CHERRY_JUICE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("cherry_juice"));
    public static Fluid CHERRY_JUICE;


    // 3. Wines, fermented drinks, then wine/cider vinegars.
    public static final ResourceKey<Fluid> WINE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("wine"));
    public static Fluid WINE;

    public static final ResourceKey<Fluid> WHITE_WINE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("white_wine"));
    public static Fluid WHITE_WINE;

    public static final ResourceKey<Fluid> CHERRY_WINE_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("cherry_wine"));
    public static Fluid CHERRY_WINE;

    public static final ResourceKey<Fluid> MEAD_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("mead"));
    public static Fluid MEAD;

    public static final ResourceKey<Fluid> CIDER_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("cider"));
    public static Fluid CIDER;

    public static final ResourceKey<Fluid> APPLE_CIDER_VINEGAR_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("apple_cider_vinegar"));
    public static Fluid APPLE_CIDER_VINEGAR;

    public static final ResourceKey<Fluid> RED_WINE_VINEGAR_KEY =
        ResourceKey.create(Registries.FLUID, ModRegistries.id("red_wine_vinegar"));
    public static Fluid RED_WINE_VINEGAR;

    private static final Map<String, FluidType> TYPES = new LinkedHashMap<>();
    static {
        TYPES.put("sheep_milk", clientTexturedType("sheep_milk", "block/fluids/sheep_milk_still", "block/fluids/sheep_milk_still", null));
        TYPES.put("whey", clientTexturedType("whey", "block/fluids/whey_still", "block/fluids/whey_still", null));
        TYPES.put("rennet", clientTexturedType("rennet", "block/fluids/rennet_still", "block/fluids/rennet_still", null));
        TYPES.put("honey", clientTexturedType("honey", "block/fluids/booze/mead_still", "block/fluids/booze/mead_still", null));
        TYPES.put("olive_oil", clientTexturedType("olive_oil", "block/fluids/olive_oil_still", "block/fluids/olive_oil_flow", "block/fluids/olive_oil_overlay"));
        TYPES.put("apple_juice", clientTexturedType("apple_juice", "block/fluids/apple_juice_still", "block/fluids/apple_juice_flow", "block/fluids/apple_juice_overlay"));
        TYPES.put("golden_apple_juice", clientTexturedType("golden_apple_juice", "block/fluids/golden_apple_juice_still", "block/fluids/golden_apple_juice_still", null));
        TYPES.put("grape_juice", clientTexturedType("grape_juice", "block/fluids/grape_juice_still", "block/fluids/grape_juice_still", null));
        TYPES.put("white_grape_juice", clientTexturedType("white_grape_juice", "block/fluids/white_grape_juice_still", "block/fluids/white_grape_juice_still", null));
        TYPES.put("cherry_juice", clientTexturedType("cherry_juice", "block/fluids/booze/cherry_juice_still", "block/fluids/booze/cherry_juice_still", null));
        TYPES.put("wine", clientTexturedType("wine", "block/fluids/booze/wine_still", "block/fluids/booze/wine_still", null));
        TYPES.put("white_wine", clientTexturedType("white_wine", "block/fluids/booze/white_wine_still", "block/fluids/booze/white_wine_still", null));
        TYPES.put("cherry_wine", clientTexturedType("cherry_wine", "block/fluids/booze/cherry_wine_still", "block/fluids/booze/cherry_wine_still", null));
        TYPES.put("mead", clientTexturedType("mead", "block/fluids/booze/mead_still", "block/fluids/booze/mead_still", null));
        TYPES.put("cider", clientTexturedType("cider", "block/fluids/booze/cider_still", "block/fluids/booze/cider_still", null));
        TYPES.put("apple_cider_vinegar", clientTexturedType("apple_cider_vinegar", "block/fluids/booze/cider_still", "block/fluids/booze/cider_still", null));
        TYPES.put("red_wine_vinegar", clientTexturedType("red_wine_vinegar", "block/fluids/booze/red_wine_vinegar_still", "block/fluids/booze/red_wine_vinegar_still", null));
    }

    // Forge 47 attaches client rendering extensions to the FluidType itself.
    private static FluidType clientTexturedType(String id, String still, String flow, String overlay) {
        return new FluidType(FluidType.Properties.create()
                .descriptionId("fluid.italiansdelight." + id).canConvertToSource(false)) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {
                    @Override public ResourceLocation getStillTexture() { return ModRegistries.id(still); }
                    @Override public ResourceLocation getFlowingTexture() { return ModRegistries.id(flow); }
                    @Override public ResourceLocation getOverlayTexture() {
                        return overlay == null ? null : ModRegistries.id(overlay);
                    }
                });
            }
        };
    }

    private static <T extends Fluid> T register(RegisterEvent.RegisterHelper<Fluid> helper,
            ResourceLocation id, T fluid) {
        helper.register(id, fluid);
        return fluid;
    }

    public static FluidType type(String id) { return TYPES.get(id); }

    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.FLUID_TYPES)) {
            TYPES.forEach((id, type) -> event.register(ForgeRegistries.Keys.FLUID_TYPES,
                    ModRegistries.id(id), () -> type));
        }
        event.register(Registries.FLUID, helper -> {
            SHEEP_MILK = register(helper, SHEEP_MILK_KEY.location(),
                    new ContainedFluid(() -> type("sheep_milk"), () -> ModItems.SHEEP_MILK_BUCKET));
            WHEY = register(helper, WHEY_KEY.location(),
                    new ContainedFluid(() -> type("whey"), () -> ModItems.WHEY_BUCKET));
            RENNET = register(helper, RENNET_KEY.location(),
                    new ContainedFluid(() -> type("rennet"), () -> ModItems.RENNET_BUCKET));
            HONEY = register(helper, HONEY_KEY.location(),
                    new ContainedFluid(() -> type("honey"), () -> ModItems.HONEY_BUCKET));
            OLIVE_OIL_STILL = register(helper, OLIVE_OIL_STILL_KEY.location(), new OliveOilFluid.Source());
            OLIVE_OIL_FLOWING = register(helper, OLIVE_OIL_FLOWING_KEY.location(), new OliveOilFluid.Flowing());
            APPLE_JUICE_STILL = register(helper, APPLE_JUICE_STILL_KEY.location(), new AppleJuiceFluid.Source());
            APPLE_JUICE_FLOWING = register(helper, APPLE_JUICE_FLOWING_KEY.location(), new AppleJuiceFluid.Flowing());
            GOLDEN_APPLE_JUICE = register(helper, GOLDEN_APPLE_JUICE_KEY.location(),
                    new ContainedFluid(() -> type("golden_apple_juice"), () -> ModItems.GOLDEN_APPLE_JUICE_BUCKET));
            GRAPE_JUICE = register(helper, GRAPE_JUICE_KEY.location(),
                    new ContainedFluid(() -> type("grape_juice"), () -> ModItems.GRAPE_JUICE_BUCKET));
            WHITE_GRAPE_JUICE = register(helper, WHITE_GRAPE_JUICE_KEY.location(),
                    new ContainedFluid(() -> type("white_grape_juice"), () -> ModItems.WHITE_GRAPE_JUICE_BUCKET));
            CHERRY_JUICE = register(helper, CHERRY_JUICE_KEY.location(),
                    new ContainedFluid(() -> type("cherry_juice"), () -> ModItems.CHERRY_JUICE_BUCKET));
            WINE = register(helper, WINE_KEY.location(),
                    new ContainedFluid(() -> type("wine"), () -> ModItems.WINE_BUCKET));
            WHITE_WINE = register(helper, WHITE_WINE_KEY.location(),
                    new ContainedFluid(() -> type("white_wine"), () -> ModItems.WHITE_WINE_BUCKET));
            CHERRY_WINE = register(helper, CHERRY_WINE_KEY.location(),
                    new ContainedFluid(() -> type("cherry_wine"), () -> ModItems.CHERRY_WINE_BUCKET));
            MEAD = register(helper, MEAD_KEY.location(),
                    new ContainedFluid(() -> type("mead"), () -> ModItems.MEAD_BUCKET));
            CIDER = register(helper, CIDER_KEY.location(),
                    new ContainedFluid(() -> type("cider"), () -> ModItems.CIDER_BUCKET));
            APPLE_CIDER_VINEGAR = register(helper, APPLE_CIDER_VINEGAR_KEY.location(),
                    new ContainedFluid(() -> type("apple_cider_vinegar"), () -> ModItems.APPLE_CIDER_VINEGAR_BUCKET));
            RED_WINE_VINEGAR = register(helper, RED_WINE_VINEGAR_KEY.location(),
                    new ContainedFluid(() -> type("red_wine_vinegar"), () -> ModItems.RED_WINE_VINEGAR_BUCKET));
        });
    }
}
