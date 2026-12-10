package dev.italiansdelight.gametest;

import dev.italiansdelight.common.block.entity.BarrelBlockEntity;
import dev.italiansdelight.common.block.entity.BrewingBarrelBlockEntity;
import dev.italiansdelight.common.pizza.*;
import dev.italiansdelight.common.registry.ModDataComponents;
import dev.italiansdelight.common.registry.ModFluids;
import dev.italiansdelight.common.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fluids.FluidUtil;
import java.util.List;
import dev.italiansdelight.common.fluid.CompatibleFluidTank;
import dev.italiansdelight.common.registry.ModBlocks;
import dev.italiansdelight.common.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Development-only smoke checks for the 1.21.1 port. */
@GameTestHolder("italiansdelight")
@PrefixGameTestTemplate(false)
public final class PortGameTests {
    private PortGameTests() {}

    private static net.minecraftforge.fluids.capability.IFluidHandler worldFluid(
            net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.core.Direction side) {
        var be = level.getBlockEntity(pos);
        return be == null ? null : be.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER, side).orElse(null);
    }

    @GameTest(template = "port_empty")
    public static void orchardSeasonCompatibility(GameTestHelper helper) {
        boolean expected = Boolean.getBoolean("italiansdelight.portSerene");
        boolean installed = net.minecraftforge.fml.ModList.get().isLoaded("sereneseasons");
        helper.assertTrue(expected == installed, "Unexpected Serene Seasons runtime presence");
        if (installed) {
            SeasonPortChecks.run(helper);
        } else {
            var level = helper.getLevel();
            var pos = helper.absolutePos(new BlockPos(1, 1, 1));
            for (var fruit : dev.italiansdelight.common.orchard.OrchardSeasonPolicy.Fruit.values()) {
                int ripe = fruit == dev.italiansdelight.common.orchard.OrchardSeasonPolicy.Fruit.CHERRY ? 5 : 4;
                helper.assertTrue(dev.italiansdelight.common.orchard.OrchardSeasonPolicy.maxStage(level, pos, fruit, ripe) == ripe,
                    "Orchard without Serene Seasons must not be restricted");
                helper.assertTrue(dev.italiansdelight.common.orchard.OrchardSeasonPolicy.foliagePhase(level, pos, fruit) == 0,
                    "Orchard without Serene Seasons must remain green");
            }
            dev.italiansdelight.ItaliansDelight.LOGGER.info("IDR_SEASON_PROFILE_PASS installed=false");
        }
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void pizzaOvenFuel(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(1, 1, 1));
        var state = ModBlocks.PIZZA_OVEN.defaultBlockState();
        level.setBlock(pos, state, net.minecraft.world.level.block.Block.UPDATE_ALL);
        var oven = (dev.italiansdelight.common.block.entity.PizzaOvenBlockEntity) level.getBlockEntity(pos);
        helper.assertTrue(oven != null, "Pizza oven block entity missing");
        var player = helper.makeMockPlayer();
        var inv = player.getInventory();
        var serverMenu = oven.createMenu(1, inv, player);
        var clientMenu = new dev.italiansdelight.common.block.entity.container.PizzaOvenMenu(2, inv);
        for (var item : new net.minecraft.world.item.Item[]{Items.COAL, Items.CHARCOAL,
                Items.OAK_PLANKS, Items.LAVA_BUCKET}) {
            var stack = new ItemStack(item);
            int vanilla = net.minecraftforge.common.ForgeHooks.getBurnTime(stack,
                    net.minecraft.world.item.crafting.RecipeType.SMELTING);
            helper.assertTrue(vanilla > 0
                    && dev.italiansdelight.common.block.entity.PizzaOvenBlockEntity.fuelBurnTime(stack) == vanilla,
                    "Incorrect vanilla fuel duration for " + item);
            helper.assertTrue(serverMenu.getSlot(1).mayPlace(stack) && clientMenu.getSlot(1).mayPlace(stack)
                    && oven.canPlaceItemThroughFace(1, stack, net.minecraft.core.Direction.NORTH),
                    "Valid fuel rejected by menu or side hopper: " + item);
        }
        var invalid = new ItemStack(Items.COBBLESTONE);
        helper.assertTrue(!serverMenu.getSlot(1).mayPlace(invalid)
                && !clientMenu.getSlot(1).mayPlace(invalid)
                && !oven.canPlaceItemThroughFace(1, invalid, net.minecraft.core.Direction.NORTH),
                "Non-fuel accepted");
        inv.setItem(9, new ItemStack(Items.COAL, 2));
        helper.assertTrue(!serverMenu.quickMoveStack(player, 3).isEmpty()
                && oven.getItem(1).is(Items.COAL) && oven.getItem(1).getCount() == 2,
                "Fuel shift-click rejected");
        dev.italiansdelight.common.block.entity.PizzaOvenBlockEntity.serverTick(level, pos, level.getBlockState(pos), oven);
        helper.assertTrue(oven.getItem(1).getCount() == 2
                && !level.getBlockState(pos).getValue(dev.italiansdelight.common.block.PizzaOvenBlock.LIT),
                "Idle oven spent fuel");
        var raw = PizzaCreativeSamples.createMixed(false);
        var expected = PizzaBaking.previewCookedPizza(raw);
        oven.setItem(0, raw);
        int ticks = PizzaBaking.MAX_PROGRESS / PizzaBaking.Oven.PIZZA_OVEN.unitsPerTick();
        for (int tick = 0; tick < ticks; tick++)
            dev.italiansdelight.common.block.entity.PizzaOvenBlockEntity.serverTick(level, pos, level.getBlockState(pos), oven);
        helper.assertTrue(oven.getItem(0).isEmpty()
                && ItemStack.isSameItemSameTags(expected, oven.getItem(2))
                && oven.getItem(1).getCount() == 1
                && level.getBlockState(pos).getValue(dev.italiansdelight.common.block.PizzaOvenBlock.LIT),
                "Coal must ignite and bake the complete pizza with toppings in 400 ticks");
        // Test a fresh oven for lava rather than reusing the coal's burn time.
        level.removeBlock(pos, false);
        level.setBlock(pos, state, net.minecraft.world.level.block.Block.UPDATE_ALL);
        oven = (dev.italiansdelight.common.block.entity.PizzaOvenBlockEntity) level.getBlockEntity(pos);
        oven.setItem(0, PizzaCreativeSamples.createMixed(false));
        oven.setItem(1, new ItemStack(Items.LAVA_BUCKET));
        dev.italiansdelight.common.block.entity.PizzaOvenBlockEntity.serverTick(level, pos, level.getBlockState(pos), oven);
        helper.assertTrue(oven.getItem(1).is(Items.BUCKET)
                && level.getBlockState(pos).getValue(dev.italiansdelight.common.block.PizzaOvenBlock.LIT),
                "Lava must ignite and leave its empty bucket");
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void recipeReload(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : new String[] {
                "almond_cake", "olive_boat", "pizza_smelting", "pizza_smoking",
                "pizza_crafting", "cheese_vat/curd", "cooking/pasta_alla_carbonara",
                "cutting/almond_cake_slice", "pizza_reassembly", "panettone", "pandoro", "ciambellone", "frittata_di_patate_from_slices", "cooking/hot_chocolate", "smelting/lasagna" }) {
            helper.assertTrue(recipes.byKey(ModRegistries.id(id)).isPresent(),
                "Missing or invalid recipe: " + id);
        }
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void christmasPizzaReassembly(GameTestHelper helper) {
        var slices = new java.util.ArrayList<ItemStack>();
        var mixed = ModDataComponents.get(PizzaCreativeSamples.createMixed(true), ModDataComponents.PIZZA_CONTENTS);
        for (int q : new int[]{1,3,0,2}) slices.add(PizzaSliceFactory.create(mixed, q));
        var result = dev.italiansdelight.common.crafting.PizzaReassemblyRecipe.reassemble(slices);
        helper.assertTrue(result.is(ModItems.COOKED_PIZZA), "Four cooked slices must reassemble");
        var data = ModDataComponents.get(result, ModDataComponents.PIZZA_CONTENTS);
        for (int q = 0; q < 4; q++)
            helper.assertTrue(PizzaSliceData.fromPizza(data, q).equals(PizzaSliceData.fromPizza(mixed, q)), "Quarter flavor must survive");
        helper.assertTrue(dev.italiansdelight.common.crafting.PizzaReassemblyRecipe.reassemble(slices.subList(0,3)).isEmpty(), "Three slices cannot reassemble");
        helper.assertTrue(dev.italiansdelight.common.crafting.PizzaReassemblyRecipe.reassemble(List.of(slices.get(0), slices.get(1), slices.get(2), new ItemStack(Items.BREAD))).isEmpty(), "Non-pizza ingredient accepted");
        var saved = ItemStack.of(result.save(new CompoundTag()));
        helper.assertTrue(ItemStack.isSameItemSameTags(result, saved), "Reassembled pizza NBT roundtrip");
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void christmasFoodStates(GameTestHelper helper) {
        var knives = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, new net.minecraft.resources.ResourceLocation("c", "tools/knife"));
        helper.assertTrue(new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get()).is(knives), "Native Farmer's Delight knife must be recognized by Christmas breads");
        for (var block : new net.minecraft.world.level.block.Block[]{ModBlocks.PANETTONE, ModBlocks.PANDORO, ModBlocks.CIAMBELLONE}) {
            helper.assertTrue(block.defaultBlockState().getValue(dev.italiansdelight.common.block.ChristmasBreadBlock.BITES) == 0, "Whole Christmas bread must have four portions");
            helper.assertTrue(block.getStateDefinition().getPossibleStates().size() == 16, "Four bites and four rotations required");
        }
        for (var block : new net.minecraft.world.level.block.Block[]{ModBlocks.COLD_CUTS_BOARD, ModBlocks.CHEESE_BOARD, ModBlocks.MIXED_BOARD, ModBlocks.CHRISTMAS_DESSERT_PLATTER}) {
            var feast = (vectorwing.farmersdelight.common.block.FeastBlock) block;
            helper.assertTrue(feast.getMaxServings() == 8, "Antipasti board must have eight portions");
            for (int n = 1; n <= 8; n++) helper.assertTrue(!feast.getServingItem(block.defaultBlockState().setValue(feast.getServingsProperty(), n)).isEmpty(), "Missing board portion");
        }
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void allPackagedRecipes(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        var resources = helper.getLevel().getServer().getResourceManager()
            .listResources("recipes", id -> id.getNamespace().equals("italiansdelight")
                && id.getPath().endsWith(".json"));
        helper.assertTrue(resources.size() >= 270, "Missing packaged recipe resources");
        for (var file : resources.keySet()) {
            String path = file.getPath();
            var id = ModRegistries.id(path.substring("recipes/".length(), path.length() - ".json".length()));
            helper.assertTrue(recipes.byKey(id).isPresent(), "Recipe skipped by reload: " + id);
        }
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void cheeseVatWaterIngredient(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        var water = net.minecraft.world.item.alchemy.PotionUtils.setPotion(new ItemStack(Items.POTION), net.minecraft.world.item.alchemy.Potions.WATER);
        var healing = net.minecraft.world.item.alchemy.PotionUtils.setPotion(new ItemStack(Items.POTION), net.minecraft.world.item.alchemy.Potions.HEALING);
        for (String id : new String[]{"cheese_vat/bocconcino", "cheese_vat/fresh_provolone", "cheese_vat/rennet"}) {
            var recipe = (dev.italiansdelight.common.crafting.CheeseVatRecipe)
                recipes.byKey(ModRegistries.id(id)).orElseThrow();
            var ingredient = recipe.getIngredientsList().get(recipe.getIngredientsList().size() - 1);
            helper.assertTrue(ingredient.test(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WATER_BUCKET)),
                id + " must accept water bucket");
            helper.assertTrue(ingredient.test(water), id + " must accept water bottle");
            helper.assertTrue(!ingredient.test(healing), id + " must reject healing potion");
            helper.assertTrue(!ingredient.test(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE)),
                id + " must reject empty bottle");
        }
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void quarterTank(GameTestHelper helper) {
        var tank = new CompatibleFluidTank(1000, true, () -> true, () -> {});
        var water = new FluidStack(Fluids.WATER, 300);
        helper.assertTrue(tank.fill(water, FluidAction.SIMULATE) == 250, "Quarter rounding");
        helper.assertTrue(tank.amountMb() == 0, "Simulation must not mutate");
        helper.assertTrue(tank.fill(water, FluidAction.EXECUTE) == 250, "Water fill");
        helper.assertTrue(tank.fill(new FluidStack(Fluids.LAVA, 250), FluidAction.EXECUTE) == 0,
            "Lava must not enter this tank");
        helper.assertTrue(tank.drain(249, FluidAction.EXECUTE).isEmpty(), "Sub-quarter drain");
        helper.assertTrue(tank.drain(250, FluidAction.EXECUTE).getAmount() == 250, "Quarter drain");
        helper.assertTrue(tank.isEmptyTank(), "Tank should be empty");
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void pizzaComponentsAndBaking(GameTestHelper helper) {
        var regs = helper.getLevel().registryAccess();
        var sauce = new ItemStack(Items.BEETROOT_SOUP);
        sauce.setHoverName(Component.literal("Test topping"));
        var application = new PizzaToppingApplication(1L,
            ModRegistries.id("pizza_toppings/tomato_sauce"), sauce, 15, 15);
        var independent = new PizzaToppingApplication(1L,
            application.canonicalId(), sauce.copy(), 15, 15);
        helper.assertTrue(application.equals(independent)
            && application.hashCode() == independent.hashCode(), "Topping value equality");
        sauce.setCount(2);
        helper.assertTrue(application.originalStack().getCount() == 1, "Topping must be defensive");
        var composition = new PizzaComposition(1, 0, "north", 2L, 42L, List.of(application));
        var payload = new PizzaItemData(composition, false);
        var raw = new ItemStack(ModItems.RAW_PIZZA);
        ModDataComponents.set(raw, ModDataComponents.PIZZA_CONTENTS, payload);
        raw.setHoverName(Component.literal("Test pizza"));
        var restored = ItemStack.of(raw.save(new CompoundTag()));
        helper.assertTrue(ItemStack.matches(raw, restored), "Pizza save/reload must retain identical components");
        helper.assertTrue(PizzaBaking.finish(restored, 1199).isEmpty(), "No premature baking");
        var result = PizzaBaking.finish(restored, 1200).orElseThrow();
        helper.assertTrue(result.cookedPizza().is(ModItems.COOKED_PIZZA), "Cooked output");
        helper.assertTrue(payload.equals(ModDataComponents.get(result.cookedPizza(), ModDataComponents.PIZZA_CONTENTS)), "Toppings survive baking");
        helper.assertTrue(Component.literal("Test pizza").equals(result.cookedPizza().getHoverName()), "Custom name survives baking");
        helper.assertTrue(result.containers().size() == 1 && result.containers().get(0).is(Items.BOWL)
            && result.containers().get(0).getCount() == 1, "One deposited sauce returns one bowl");
        helper.assertTrue(restored.getCount() == 1 && restored.is(ModItems.RAW_PIZZA), "Preview does not consume input");
        var peel = new ItemStack(ModItems.PIZZA_PEEL);
        ModDataComponents.set(peel, ModDataComponents.PEEL_CARGO, new PizzaPeelCargo(result.cookedPizza()));
        var reloadedPeel = ItemStack.of(peel.save(new CompoundTag()));
        helper.assertTrue(ItemStack.matches(peel, reloadedPeel), "Peel cargo equality after save/reload");
        helper.assertTrue(ModDataComponents.get(peel, ModDataComponents.PEEL_CARGO).hashCode()
            == ModDataComponents.get(reloadedPeel, ModDataComponents.PEEL_CARGO).hashCode(), "Peel cargo hash");
        var first = PizzaSliceFactory.create(payload, 0);
        var second = PizzaSliceFactory.create(payload, 3);
        helper.assertTrue(ModDataComponents.get(first, ModDataComponents.PIZZA_SLICE_CONTENTS).equals(
            ModDataComponents.get(second, ModDataComponents.PIZZA_SLICE_CONTENTS)), "Same flavor across different quarters");
        helper.assertTrue(ItemStack.isSameItemSameTags(first, second),
            "Legacy NBT stacking must ignore the source quarter");
        var margherita = dev.italiansdelight.common.pizza.PizzaCreativeSamples.createMargherita();
        var margheritaData = ModDataComponents.get(margherita, ModDataComponents.PIZZA_CONTENTS);
        helper.assertTrue(margherita.is(ModItems.COOKED_PIZZA)
            && "margherita".equals(dev.italiansdelight.common.pizza.PizzaDisplayNames.wholePresetId(margheritaData)),
            "Creative icon must be a cooked Margherita");
        var a = PizzaSliceFactory.create(margheritaData, 0);
        for (int q = 1; q < 4; q++)
            helper.assertTrue(ItemStack.isSameItemSameTags(a, PizzaSliceFactory.create(margheritaData, q)),
                "All four Margherita slices must stack");
        var legacy = new ItemStack(ModItems.PIZZA_SLICE);
        ModDataComponents.set(legacy, ModDataComponents.PIZZA_SLICE_CONTENTS,
            dev.italiansdelight.common.pizza.PizzaSliceData.fromPizza(margheritaData, 3));
        helper.assertTrue(PizzaSliceFactory.refreshSavedSlice(legacy)
            && ItemStack.isSameItemSameTags(a, legacy), "Existing slice NBT migration");
        helper.assertTrue(!PizzaSliceFactory.refreshSavedSlice(legacy), "Migration must be idempotent");
        var mixed = dev.italiansdelight.common.pizza.PizzaCreativeSamples.createMixed(true);
        var mixedData = ModDataComponents.get(mixed, ModDataComponents.PIZZA_CONTENTS);
        helper.assertTrue(ItemStack.isSameItemSameTags(a, PizzaSliceFactory.create(mixedData, 0)),
            "Margherita from mixed pizza must stack with uniform Margherita");
        helper.assertTrue(!ItemStack.isSameItemSameTags(a, PizzaSliceFactory.create(mixedData, 1)),
            "Different flavors must remain separate");
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void vanillaNetworkRoundTrips(GameTestHelper helper) {
        NetworkPortChecks.run(helper);
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void nativeFluidContainersAndPersistence(GameTestHelper helper) {
        var fluid = new FluidStack(ModFluids.GRAPE_JUICE, 1000);
        var bottle = FluidUtil.getFluidHandler(new ItemStack(Items.GLASS_BOTTLE)).orElseThrow(() -> new IllegalStateException("Expected item fluid capability"));
        helper.assertTrue(bottle.fill(fluid, FluidAction.SIMULATE) == 250
            && bottle.getContainer().is(Items.GLASS_BOTTLE), "Simulated bottle fill does not mutate");
        helper.assertTrue(bottle.fill(new FluidStack(fluid, 249), FluidAction.EXECUTE) == 0, "Reject underfill");
        helper.assertTrue(bottle.fill(fluid, FluidAction.EXECUTE) == 250
            && bottle.getContainer().is(ModItems.GRAPE_JUICE_BOTTLE), "Bottle fill");
        helper.assertTrue(bottle.drain(249, FluidAction.EXECUTE).isEmpty(), "Reject partial bottle drain");
        helper.assertTrue(bottle.drain(250, FluidAction.EXECUTE).getAmount() == 250
            && bottle.getContainer().is(Items.GLASS_BOTTLE), "Bottle drain returns container");
        var bucket = FluidUtil.getFluidHandler(new ItemStack(ModItems.GRAPE_JUICE_BUCKET)).orElseThrow(() -> new IllegalStateException("Expected item fluid capability"));
        helper.assertTrue(bucket.drain(999, FluidAction.SIMULATE).isEmpty(), "Reject partial bucket drain");
        helper.assertTrue(bucket.drain(1000, FluidAction.EXECUTE).getAmount() == 1000
            && bucket.getContainer().is(Items.BUCKET), "Storage bucket drain returns container");
        var tank = new CompatibleFluidTank(1000, true, () -> true, () -> {});
        helper.assertTrue(tank.fill(new FluidStack(fluid, 750), FluidAction.EXECUTE) == 750, "Grape juice tank");
        helper.assertTrue(tank.fill(new FluidStack(Fluids.WATER, 250), FluidAction.EXECUTE) == 0, "Do not mix fluids");
        var data = new CompoundTag();
        tank.save(data);
        var restored = new CompatibleFluidTank(1000, true, () -> true, () -> {});
        restored.load(data, false);
        helper.assertTrue(restored.amountMb() == 750
            && (restored.currentVariant().getFluid() == ModFluids.GRAPE_JUICE), "Fluid ID and quantity survive reload");
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void brewingBarrelTransaction(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(1, 1, 1));
        var state = ModBlocks.BREWING_BARREL.defaultBlockState();
        // Detached instance: exercise the exact tick handler without depending on world timing.
        var barrel = new BrewingBarrelBlockEntity(pos, state);
        barrel.setItem(BrewingBarrelBlockEntity.INPUT_IN, new ItemStack(ModItems.GRAPE_JUICE_BOTTLE));
        BrewingBarrelBlockEntity.serverTick(level, pos, state, barrel);
        helper.assertTrue(barrel.getJuiceAmount() == 250 && barrel.getItem(BrewingBarrelBlockEntity.INPUT_IN).isEmpty()
            && barrel.getItem(BrewingBarrelBlockEntity.INPUT_OUT).is(Items.GLASS_BOTTLE), "Juice vessel transaction");
        helper.assertTrue(barrel.insertCulture(60), "Insert culture");
        var data = barrel.saveWithoutMetadata();
        data.putInt("BrewTime", BrewingBarrelBlockEntity.BREW_TIME - 1);
        var restored = new BrewingBarrelBlockEntity(pos, state);
        restored.load(data);
        helper.assertTrue(restored.getJuiceAmount() == 250 && restored.getCultureAmount() == 250
            && restored.getCultureQuality() == 60, "Brewer NBT roundtrip");
        BrewingBarrelBlockEntity.serverTick(level, pos, state, restored);
        helper.assertTrue(restored.getJuiceAmount() == 0 && restored.getWineAmount() == 250
            && restored.getOutputKind() == BrewingBarrelBlockEntity.OUTPUT_WINE, "Fermentation conserves amount");
        int quality = restored.getWineQuality();
        helper.assertTrue(quality >= 59 && quality <= 64 && restored.getCultureAmount() == 250, "Culture quality and reuse");
        restored.setItem(BrewingBarrelBlockEntity.OUTPUT_IN, new ItemStack(Items.GLASS_BOTTLE));
        BrewingBarrelBlockEntity.serverTick(level, pos, state, restored);
        var wine = restored.getItem(BrewingBarrelBlockEntity.OUTPUT_OUT);
        helper.assertTrue(restored.getWineAmount() == 0 && wine.is(ModItems.WINE_BOTTLE)
            && ModDataComponents.getOrDefault(wine, ModDataComponents.WINE_QUALITY, -1) == quality, "Bottled wine retains quality");
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void orchardBoatWood(GameTestHelper helper) {
        var level = helper.getLevel();
        var types = java.util.List.of(
            dev.italiansdelight.common.registry.ModBoats.OLIVE_BOAT_ENTITY,
            dev.italiansdelight.common.registry.ModBoats.OLIVE_CHEST_BOAT_ENTITY,
            dev.italiansdelight.common.registry.ModBoats.ALMOND_BOAT_ENTITY,
            dev.italiansdelight.common.registry.ModBoats.ALMOND_CHEST_BOAT_ENTITY,
            dev.italiansdelight.common.registry.ModBoats.FRUIT_CHERRY_BOAT_ENTITY,
            dev.italiansdelight.common.registry.ModBoats.FRUIT_CHERRY_CHEST_BOAT_ENTITY);
        var planks = java.util.List.of(ModBlocks.OLIVE_PLANKS, ModBlocks.OLIVE_PLANKS,
            ModBlocks.ALMOND_PLANKS, ModBlocks.ALMOND_PLANKS, ModBlocks.FRUIT_CHERRY_PLANKS, ModBlocks.FRUIT_CHERRY_PLANKS);
        var drops = java.util.List.of(
            dev.italiansdelight.common.registry.ModBoats.OLIVE_BOAT_ITEM,
            dev.italiansdelight.common.registry.ModBoats.OLIVE_CHEST_BOAT_ITEM,
            dev.italiansdelight.common.registry.ModBoats.ALMOND_BOAT_ITEM,
            dev.italiansdelight.common.registry.ModBoats.ALMOND_CHEST_BOAT_ITEM,
            dev.italiansdelight.common.registry.ModBoats.FRUIT_CHERRY_BOAT_ITEM,
            dev.italiansdelight.common.registry.ModBoats.FRUIT_CHERRY_CHEST_BOAT_ITEM);
        for (int i = 0; i < types.size(); i++) {
            var boat = (net.minecraft.world.entity.vehicle.Boat) types.get(i).create(level);
            helper.assertTrue(boat != null && boat.getDropItem() == drops.get(i), "Incorrect orchard boat drop");
            helper.assertTrue(dev.italiansdelight.common.registry.ModBoats.planksFor(boat, net.minecraft.world.level.block.Blocks.OAK_PLANKS)
                == planks.get(i), "Incorrect orchard boat fall-damage planks");
            boat.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void customBlockModels(GameTestHelper helper) {
        int checked = 0;
        for (var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
            var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals("italiansdelight")) continue;
            if (!(block instanceof dev.italiansdelight.common.block.AgingCheeseBlock
                    || block instanceof dev.italiansdelight.common.block.BarrelBlock
                    || block instanceof dev.italiansdelight.common.block.BrewingBarrelBlock
                    || block instanceof dev.italiansdelight.common.block.CheeseAgingRackBlock
                    || block instanceof dev.italiansdelight.common.block.CheeseHookBlock
                    || block instanceof dev.italiansdelight.common.block.CheeseVatBlock
                    || block instanceof dev.italiansdelight.common.block.CrushingTubBlock
                    || block instanceof dev.italiansdelight.common.block.PizzaOvenBlock)) continue;
            for (var state : block.getStateDefinition().getPossibleStates()) {
                helper.assertTrue(state.getRenderShape() == net.minecraft.world.level.block.RenderShape.MODEL,
                    "Missing world model render shape: " + id + " " + state);
            }
            checked++;
        }
        helper.assertTrue(checked >= 59, "Expected all custom block families and their wood variants");
        helper.assertTrue(ModBlocks.CHEESE_HOOK_OCCUPIED_SPACE.defaultBlockState().getRenderShape()
            == net.minecraft.world.level.block.RenderShape.INVISIBLE,
            "Reserved hanging cheese space must remain invisible");
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void optionalThirstIntegration(GameTestHelper helper) {
        String profile = System.getProperty("italiansdelight.portThirst", "none");
        var mods = net.minecraftforge.fml.ModList.get();
        if (profile.equals("none")) {
            helper.succeed();
            return;
        }
        String modId = switch (profile) {
            case "twt" -> "thirst";
            case "twt2" -> "thirstwastaken2";
            case "tan" -> "toughasnails";
            default -> throw new IllegalStateException("Unknown thirst profile: " + profile);
        };
        helper.assertTrue(mods.isLoaded(modId), "Expected optional mod missing: " + modId);
        ItemStack[] beverages = {
            new ItemStack(ModItems.APPLE_JUICE_BOTTLE),
            new ItemStack(ModItems.GRAPE_JUICE_BOTTLE),
            new ItemStack(ModItems.WHITE_GRAPE_JUICE_BOTTLE),
            new ItemStack(ModItems.SHEEP_MILK_BOTTLE),
            new ItemStack(ModItems.WINE_BOTTLE)
        };
        int[] thirst = {6, 6, 4, 2};
        int[] quenched = {4, 4, 0, 0};
        try {
            if (profile.equals("twt")) {
                var api = Class.forName("dev.ghen.thirst.api.ThirstHelper");
                var restores = api.getMethod("itemRestoresThirst", ItemStack.class);
                var value = api.getMethod("getThirst", ItemStack.class);
                var saturation = api.getMethod("getQuenched", ItemStack.class);
                for (int i = 0; i < beverages.length; i++) {
                    helper.assertTrue(Boolean.TRUE.equals(restores.invoke(null, beverages[i]))
                        && ((Integer) value.invoke(null, beverages[i])) == thirst[i]
                        && ((Integer) saturation.invoke(null, beverages[i])) == quenched[i],
                        "Unexpected TWT hydration: " + beverages[i]);
                }
                var oil = new ItemStack(ModItems.OLIVE_OIL_BOTTLE);
                helper.assertTrue(!Boolean.TRUE.equals(restores.invoke(null, oil))
                    || ((Integer) value.invoke(null, oil)) == 0, "Oil must not hydrate");
            } else if (profile.equals("twt2")) {
                var api = Class.forName("com.thirstwastaken2.api.ThirstApi");
                var values = api.getMethod("thirstValues", ItemStack.class);
                for (int i = 0; i < beverages.length; i++) {
                    int[] result = (int[]) values.invoke(null, beverages[i]);
                    helper.assertTrue(result != null && result.length >= 2
                        && result[0] == thirst[i] && result[1] == quenched[i],
                        "Unexpected TW2 hydration: " + beverages[i]);
                }
                int[] oil = (int[]) values.invoke(null, new ItemStack(ModItems.OLIVE_OIL_BOTTLE));
                helper.assertTrue(oil == null || oil[0] == 0, "Oil must not hydrate");
            } else if (profile.equals("tan")) {
                var tags = Class.forName("toughasnails.init.ModTags$Items");
                var values = tags.getMethod("getThirstRestored", ItemStack.class);
                for (int i = 0; i < beverages.length; i++) {
                    int result = (Integer) values.invoke(null, beverages[i]);
                    helper.assertTrue(result == thirst[i], "Unexpected TAN thirst: " + beverages[i]);
                    var hydration = net.minecraft.tags.TagKey.create(
                        net.minecraft.core.registries.Registries.ITEM,
                        new net.minecraft.resources.ResourceLocation("toughasnails",
                            "hydration/" + thirst[i] * 10 + "_hydration_drinks"));
                    helper.assertTrue(beverages[i].is(hydration), "Missing TAN hydration tag: " + beverages[i]);
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Optional thirst API incompatible: " + modId, e);
        }
        dev.italiansdelight.ItaliansDelight.LOGGER.info("IDR_THIRST_PROFILE_PASS profile={}", profile);
        helper.succeed();
    }

    @GameTest(template = "port_empty")
    public static void nativeWorldFluidCapabilities(GameTestHelper helper) {
        var level = helper.getLevel();
        var relative = new BlockPos(1, 1, 1);
        var pos = helper.absolutePos(relative);
        var cap = net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER;
        var side = net.minecraft.core.Direction.UP;
        // Test actual world capability lookups, as used by NeoForge pipe mods,
        // rather than only testing a detached tank.
        for (var block : new net.minecraft.world.level.block.Block[]{ModBlocks.BARREL, ModBlocks.OLIVE_BARREL}) {
            helper.setBlock(relative, block);
            var handler = worldFluid(level, pos, side);
            helper.assertTrue(handler != null, "Missing barrel fluid capability");
            helper.assertTrue(handler.getTankCapacity(0) == 16000, "Barrel capacity");
            var juice = new FluidStack(ModFluids.GRAPE_JUICE, 1000);
            helper.assertTrue(handler.fill(juice, FluidAction.SIMULATE) == 1000
                && handler.getFluidInTank(0).isEmpty(), "Pipe simulation must not mutate barrel");
            helper.assertTrue(handler.fill(juice, FluidAction.EXECUTE) == 1000, "Pipe fill");
            helper.assertTrue(handler.fill(new FluidStack(ModFluids.WHITE_GRAPE_JUICE, 250), FluidAction.EXECUTE) == 0,
                "Pipe cannot mix grape juice variants");
            helper.assertTrue(handler.drain(250, FluidAction.SIMULATE).getAmount() == 250
                && handler.getFluidInTank(0).getAmount() == 1000, "Pipe drain simulation");
            var extracted = handler.drain(250, FluidAction.EXECUTE);
            helper.assertTrue((extracted.getFluid() == ModFluids.GRAPE_JUICE) && extracted.getAmount() == 250
                && handler.getFluidInTank(0).getAmount() == 750, "Pipe extraction");
            helper.setBlock(relative, net.minecraft.world.level.block.Blocks.AIR);
            helper.assertTrue(worldFluid(level, pos, side) == null, "Removed barrel must expose no capability");
        }
        helper.setBlock(relative, ModBlocks.FLUID_CAULDRON);
        var cauldron = worldFluid(level, pos, side);
        helper.assertTrue(cauldron != null && cauldron.getTankCapacity(0) == 1000, "Cauldron capability");
        helper.assertTrue(cauldron.fill(new FluidStack(ModFluids.GRAPE_JUICE, 799), FluidAction.EXECUTE) == 750,
            "Cauldron rounds to quarter buckets");
        helper.assertTrue(level.getBlockState(pos).getValue(dev.italiansdelight.common.block.FluidCauldronBlock.LEVEL) == 3,
            "Pipe fill updates cauldron level");
        helper.assertTrue(cauldron.drain(750, FluidAction.EXECUTE).getAmount() == 750,
            "Pipe empties cauldron");
        helper.assertTrue(level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.CAULDRON)
            && level.getBlockEntity(pos) == null, "Empty cauldron restores vanilla block");
        // Forge 1.20.1 uses BE-backed capabilities. The vanilla empty
        // cauldron has no BE; it must not expose the removed IDR handler.
        helper.assertTrue(worldFluid(level, pos, side) == null,
            "Empty vanilla cauldron must not expose the old IDR handler");
        helper.succeed();
    }

    @GameTest(template = "port_empty", timeoutTicks = 100)
    public static void optionalCreateFluidEndpoint(GameTestHelper helper) {
        if (!Boolean.getBoolean("italiansdelight.portCreate")
                && !Boolean.getBoolean("italiansdelight.portCreateAddition")) {
            helper.succeed();
            return;
        }
        helper.assertTrue(net.minecraftforge.fml.ModList.get().isLoaded("create"),
            "Create integration profile must load the actual mod");
        if (Boolean.getBoolean("italiansdelight.portCreateAddition")) {
            helper.assertTrue(net.minecraftforge.fml.ModList.get().isLoaded("createaddition"),
                "Create Crafts & Additions profile must load the actual mod");
        }
        var level = helper.getLevel();
        var blocks = net.minecraft.core.registries.BuiltInRegistries.BLOCK;
        var pipeId = new net.minecraft.resources.ResourceLocation("create", "fluid_pipe");
        var tankId = new net.minecraft.resources.ResourceLocation("create", "fluid_tank");
        helper.assertTrue(blocks.containsKey(pipeId) && blocks.containsKey(tankId), "Create blocks not registered");
        var barrelRelative = new BlockPos(1, 1, 1);
        var pipeRelative = new BlockPos(2, 1, 1);
        var tankRelative = new BlockPos(1, 1, 2);
        var barrelPos = helper.absolutePos(barrelRelative);
        var pipePos = helper.absolutePos(pipeRelative);
        var tankPos = helper.absolutePos(tankRelative);
        helper.setBlock(barrelRelative, ModBlocks.BARREL);
        helper.setBlock(pipeRelative, blocks.get(pipeId));
        helper.setBlock(tankRelative, blocks.get(tankId));
        helper.runAfterDelay(10, () -> {
            var cap = net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER;
            var up = net.minecraft.core.Direction.UP;
            var side = net.minecraft.core.Direction.WEST;
            var barrel = worldFluid(level, barrelPos, side.getOpposite());
            var target = worldFluid(level, tankPos, up);
            var pipe = level.getBlockEntity(pipePos);
            helper.assertTrue(barrel != null && target != null && pipe != null,
                "IDR barrel/Create pipe/tank failed to initialize");
            var juice = new FluidStack(ModFluids.GRAPE_JUICE, 1000);
            helper.assertTrue(barrel.fill(juice, FluidAction.EXECUTE) == 1000, "Seed barrel");
            try {
                // Reflection is confined to this opt-in test, not gameplay.
                // Exercise Create's actual pipe endpoint discovery and 1 mB
                // source probe rather than merely checking the mod list.
                var propagator = Class.forName("com.simibubi.create.content.fluids.FluidPropagator");
                var endpoint = propagator.getMethod("hasFluidCapability",
                    net.minecraft.world.level.BlockGetter.class, BlockPos.class, net.minecraft.core.Direction.class);
                helper.assertTrue(Boolean.TRUE.equals(endpoint.invoke(null, level, barrelPos, side.getOpposite())),
                    "Create does not recognize the IDR barrel as a fluid endpoint");
                var faceType = Class.forName("net.createmod.catnip.math.BlockFace");
                var face = faceType.getConstructor(BlockPos.class, net.minecraft.core.Direction.class)
                    .newInstance(pipePos, side);
                var sourceType = Class.forName("com.simibubi.create.content.fluids.FlowSource$FluidHandler");
                var source = sourceType.getConstructor(faceType).newInstance(face);
                sourceType.getMethod("manageSource", net.minecraft.world.level.Level.class).invoke(source, level);
                java.util.function.Predicate<FluidStack> filter = stack -> (stack.getFluid() == ModFluids.GRAPE_JUICE);
                var probe = (FluidStack) sourceType.getMethod("provideFluid", java.util.function.Predicate.class)
                    .invoke(source, filter);
                helper.assertTrue((probe.getFluid() == ModFluids.GRAPE_JUICE) && probe.getAmount() == 1
                    && barrel.getFluidInTank(0).getAmount() == 1000, "Create source probe must not consume fluid");
                var provider = sourceType.getMethod("provideHandler").invoke(source);
                helper.assertTrue(provider != null, "Create endpoint cache missing");
                var sourceHandler = (net.minecraftforge.fluids.capability.IFluidHandler)
                    ((net.minecraftforge.common.util.LazyOptional<?>) provider).orElse(null);
                helper.assertTrue(sourceHandler != null, "Create endpoint cannot obtain IDR handler");
                // Real Create tank as destination, transfer using the native
                // simulate/execute handshake. This does not claim pump kinetics.
                var simulated = FluidUtil.tryFluidTransfer(target, sourceHandler, 375, false);
                helper.assertTrue((simulated.getFluid() == ModFluids.GRAPE_JUICE) && simulated.getAmount() == 375
                    && barrel.getFluidInTank(0).getAmount() == 1000 && target.getFluidInTank(0).isEmpty(),
                    "Simulation changed the tanks or rejected a partial amount");
                var moved = FluidUtil.tryFluidTransfer(target, sourceHandler, 375, true);
                helper.assertTrue((moved.getFluid() == ModFluids.GRAPE_JUICE) && moved.getAmount() == 375
                    && barrel.getFluidInTank(0).getAmount() == 625
                    && (target.getFluidInTank(0).getFluid() == ModFluids.GRAPE_JUICE)
                    && target.getFluidInTank(0).getAmount() == 375,
                    "IDR to Create transfer lost fluid");
                helper.assertTrue(target.fill(new FluidStack(ModFluids.WHITE_GRAPE_JUICE, 1),
                    FluidAction.SIMULATE) == 0, "Create tank mixed distinct juices");
                var returned = FluidUtil.tryFluidTransfer(sourceHandler, target, 375, true);
                helper.assertTrue(returned.getAmount() == 375 && target.getFluidInTank(0).isEmpty()
                    && barrel.getFluidInTank(0).getAmount() == 1000, "Create to IDR return lost fluid");
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Create endpoint API changed", e);
            }
            dev.italiansdelight.ItaliansDelight.LOGGER.info("IDR_CREATE_ENDPOINT_PASS volume=1000");
            helper.succeed();
        });
    }

    @GameTest(template = "port_empty")
    public static void barrelRegistration(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.BARREL);
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(pos))
            instanceof BarrelBlockEntity, "Registered barrel must create its block entity");
        helper.succeed();
    }
}
