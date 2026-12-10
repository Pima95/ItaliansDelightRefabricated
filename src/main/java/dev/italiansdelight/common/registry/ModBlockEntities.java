package dev.italiansdelight.common.registry;

import dev.italiansdelight.common.block.entity.CheeseVatBlockEntity;
import dev.italiansdelight.common.block.entity.BarrelBlockEntity;
import dev.italiansdelight.common.block.entity.BrewingBarrelBlockEntity;
import dev.italiansdelight.common.block.entity.CrushingTubBlockEntity;
import dev.italiansdelight.common.block.entity.FluidCauldronBlockEntity;
import dev.italiansdelight.common.block.entity.PizzaDoughBlockEntity;
import dev.italiansdelight.common.block.entity.PizzaOvenBlockEntity;
import dev.italiansdelight.common.block.entity.CookedPizzaBlockEntity;
import dev.italiansdelight.common.block.entity.CheeseAgingRackBlockEntity;
import dev.italiansdelight.common.block.entity.CheeseHookBlockEntity;
import dev.italiansdelight.common.block.entity.AgingCheeseBlockEntity;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Central registry for Italian's Delight BlockEntities.
 */

public final class ModBlockEntities {

    private ModBlockEntities() {
    }

    // Separate persistent data for the four physical quarters of a dough pizza.
    public static final BlockEntityType<PizzaDoughBlockEntity> PIZZA_DOUGH =
        register("pizza_dough", PizzaDoughBlockEntity::new, ModBlocks.PIZZA_DOUGH);

    public static final BlockEntityType<CookedPizzaBlockEntity> COOKED_PIZZA =
        register("cooked_pizza", CookedPizzaBlockEntity::new, ModBlocks.COOKED_PIZZA);

    public static final BlockEntityType<PizzaOvenBlockEntity> PIZZA_OVEN =
        register("pizza_oven", PizzaOvenBlockEntity::new, ModBlocks.PIZZA_OVEN);

    public static final BlockEntityType<CrushingTubBlockEntity> CRUSHING_TUB =
        register("crushing_tub", CrushingTubBlockEntity::new, ModBlocks.CRUSHING_TUB);

    public static final BlockEntityType<BrewingBarrelBlockEntity> BREWING_BARREL =
        register("brewing_barrel", BrewingBarrelBlockEntity::new, ModBlocks.BREWING_BARREL,
            ModBlocks.SPRUCE_BREWING_BARREL,
            ModBlocks.BIRCH_BREWING_BARREL,
            ModBlocks.JUNGLE_BREWING_BARREL,
            ModBlocks.ACACIA_BREWING_BARREL,
            ModBlocks.DARK_OAK_BREWING_BARREL,
            ModBlocks.MANGROVE_BREWING_BARREL,
            ModBlocks.CHERRY_BREWING_BARREL,
            ModBlocks.PALE_OAK_BREWING_BARREL,
            ModBlocks.BAMBOO_BREWING_BARREL,
            ModBlocks.CRIMSON_BREWING_BARREL,
            ModBlocks.WARPED_BREWING_BARREL,
            ModBlocks.OLIVE_BREWING_BARREL,
            ModBlocks.ALMOND_BREWING_BARREL,
            ModBlocks.FRUIT_CHERRY_BREWING_BARREL);

    public static final BlockEntityType<BarrelBlockEntity> BARREL =
        register("barrel", BarrelBlockEntity::new, ModBlocks.BARREL);
    public static final BlockEntityType<FluidCauldronBlockEntity> FLUID_CAULDRON =
        register("fluid_cauldron", FluidCauldronBlockEntity::new, ModBlocks.FLUID_CAULDRON);

    public static final BlockEntityType<CheeseVatBlockEntity> CHEESE_VAT =
        register(
            "cheese_vat",
            CheeseVatBlockEntity::new,
            ModBlocks.CHEESE_VAT
        );

    public static final BlockEntityType<AgingCheeseBlockEntity> AGING_CHEESE =
        register(
            "aging_cheese",
            AgingCheeseBlockEntity::new,
            ModBlocks.AGING_CHEESE
        );

    public static final BlockEntityType<CheeseHookBlockEntity> CHEESE_HOOK =
        register(
            "cheese_hook",
            CheeseHookBlockEntity::new,
            ModBlocks.CHEESE_HOOK
        );

    public static final BlockEntityType<CheeseAgingRackBlockEntity> CHEESE_AGING_RACK =
        register(
            "cheese_aging_rack",
            CheeseAgingRackBlockEntity::new,
            ModBlocks.OAK_CHEESE_AGING_RACK,
            ModBlocks.SPRUCE_CHEESE_AGING_RACK,
            ModBlocks.BIRCH_CHEESE_AGING_RACK,
            ModBlocks.JUNGLE_CHEESE_AGING_RACK,
            ModBlocks.ACACIA_CHEESE_AGING_RACK,
            ModBlocks.DARK_OAK_CHEESE_AGING_RACK,
            ModBlocks.MANGROVE_CHEESE_AGING_RACK,
            ModBlocks.CHERRY_CHEESE_AGING_RACK,
            ModBlocks.PALE_OAK_CHEESE_AGING_RACK,
            ModBlocks.BAMBOO_CHEESE_AGING_RACK,
            ModBlocks.CRIMSON_CHEESE_AGING_RACK,
            ModBlocks.WARPED_CHEESE_AGING_RACK,
            ModBlocks.OLIVE_CHEESE_AGING_RACK,
            ModBlocks.ALMOND_CHEESE_AGING_RACK,
            ModBlocks.FRUIT_CHERRY_CHEESE_AGING_RACK
        );

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> BlockEntityType<T> register(
        String name,
        FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory,
        net.minecraft.world.level.block.Block... blocks
    ) {
        return Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ModRegistries.id(name),
            FabricBlockEntityTypeBuilder.<T>create(entityFactory, blocks).build()
        );
    }

    public static void register() {
        // Native 26.2 shelf: register our wood variant with the same type as
        // the vanilla shelves, so three-item storage, persistence and the
        // existing shelf item renderer work on modded olive blocks.
        CRUSHING_TUB.addSupportedBlock(ModBlocks.SPRUCE_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.BIRCH_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.JUNGLE_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.ACACIA_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.DARK_OAK_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.MANGROVE_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.CHERRY_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.PALE_OAK_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.BAMBOO_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.CRIMSON_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.WARPED_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.OLIVE_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.ALMOND_CRUSHING_TUB);
        CRUSHING_TUB.addSupportedBlock(ModBlocks.FRUIT_CHERRY_CRUSHING_TUB);

        BARREL.addSupportedBlock(ModBlocks.SPRUCE_BARREL);
        BARREL.addSupportedBlock(ModBlocks.BIRCH_BARREL);
        BARREL.addSupportedBlock(ModBlocks.JUNGLE_BARREL);
        BARREL.addSupportedBlock(ModBlocks.ACACIA_BARREL);
        BARREL.addSupportedBlock(ModBlocks.DARK_OAK_BARREL);
        BARREL.addSupportedBlock(ModBlocks.MANGROVE_BARREL);
        BARREL.addSupportedBlock(ModBlocks.CHERRY_BARREL);
        BARREL.addSupportedBlock(ModBlocks.PALE_OAK_BARREL);
        BARREL.addSupportedBlock(ModBlocks.BAMBOO_BARREL);
        BARREL.addSupportedBlock(ModBlocks.CRIMSON_BARREL);
        BARREL.addSupportedBlock(ModBlocks.WARPED_BARREL);
        BARREL.addSupportedBlock(ModBlocks.OLIVE_BARREL);
        BARREL.addSupportedBlock(ModBlocks.ALMOND_BARREL);
        BARREL.addSupportedBlock(ModBlocks.FRUIT_CHERRY_BARREL);

        BlockEntityType.SHELF.addSupportedBlock(ModBlocks.OLIVE_SHELF);
        BlockEntityType.SHELF.addSupportedBlock(ModBlocks.ALMOND_SHELF);
        BlockEntityType.SHELF.addSupportedBlock(ModBlocks.FRUIT_CHERRY_SHELF);

        // Vanilla sign block entities keep writable text, both sides and dye.
        // Keep their four modded block variants in the vanilla BE type.
        BlockEntityType.SIGN.addSupportedBlock(ModBlocks.OLIVE_SIGN);
        BlockEntityType.SIGN.addSupportedBlock(ModBlocks.OLIVE_WALL_SIGN);
        BlockEntityType.SIGN.addSupportedBlock(ModBlocks.ALMOND_SIGN);
        BlockEntityType.SIGN.addSupportedBlock(ModBlocks.ALMOND_WALL_SIGN);
        BlockEntityType.SIGN.addSupportedBlock(ModBlocks.FRUIT_CHERRY_SIGN);
        BlockEntityType.SIGN.addSupportedBlock(ModBlocks.FRUIT_CHERRY_WALL_SIGN);
        BlockEntityType.HANGING_SIGN.addSupportedBlock(ModBlocks.OLIVE_HANGING_SIGN);
        BlockEntityType.HANGING_SIGN.addSupportedBlock(ModBlocks.OLIVE_WALL_HANGING_SIGN);
        BlockEntityType.HANGING_SIGN.addSupportedBlock(ModBlocks.ALMOND_HANGING_SIGN);
        BlockEntityType.HANGING_SIGN.addSupportedBlock(ModBlocks.ALMOND_WALL_HANGING_SIGN);
        BlockEntityType.HANGING_SIGN.addSupportedBlock(ModBlocks.FRUIT_CHERRY_HANGING_SIGN);
        BlockEntityType.HANGING_SIGN.addSupportedBlock(ModBlocks.FRUIT_CHERRY_WALL_HANGING_SIGN);

        // Reuse Farmer's Delight 27-slot cabinet BE: it already implements
        // screen, automation, sounds, comparator, save and open/close state.
        vectorwing.farmersdelight.common.registry.ModBlockEntityTypes.CABINET.get()
            .addSupportedBlock(ModBlocks.OLIVE_CABINET);
        vectorwing.farmersdelight.common.registry.ModBlockEntityTypes.CABINET.get()
            .addSupportedBlock(ModBlocks.ALMOND_CABINET);
        vectorwing.farmersdelight.common.registry.ModBlockEntityTypes.CABINET.get()
            .addSupportedBlock(ModBlocks.FRUIT_CHERRY_CABINET);
    }
}
