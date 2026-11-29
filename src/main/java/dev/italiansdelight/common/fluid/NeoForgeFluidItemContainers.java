package dev.italiansdelight.common.fluid;

import dev.italiansdelight.common.registry.ModFluids;
import dev.italiansdelight.common.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import java.util.IdentityHashMap;
import java.util.Map;

/** Fixed-volume, lossless container swaps. Alcoholic quality remains in
 * the brewer-specific IO; native vanilla bucket capabilities are not replaced.
 */
public final class NeoForgeFluidItemContainers {
    private NeoForgeFluidItemContainers() {}
    private record Portion(Item full, Item empty, Fluid fluid, int amount) {}
    private static final Map<Fluid, Portion> BOTTLES = new IdentityHashMap<>();

    private static final Map<Item, Portion> FULL = new IdentityHashMap<>();

    public static void register() {
        storageOnly(ModFluids.SHEEP_MILK, ModItems.SHEEP_MILK_BUCKET, ModItems.SHEEP_MILK_BOTTLE);
        storageOnly(ModFluids.WHEY, ModItems.WHEY_BUCKET, ModItems.WHEY_BOTTLE);
        storageOnly(ModFluids.RENNET, ModItems.RENNET_BUCKET, ModItems.RENNET);
        storageOnly(ModFluids.APPLE_CIDER_VINEGAR, ModItems.APPLE_CIDER_VINEGAR_BUCKET, ModItems.APPLE_CIDER_VINEGAR);
        storageOnly(ModFluids.CHERRY_JUICE, ModItems.CHERRY_JUICE_BUCKET, ModItems.CHERRY_JUICE_BOTTLE);
        storageOnly(ModFluids.RED_WINE_VINEGAR, ModItems.RED_WINE_VINEGAR_BUCKET, ModItems.RED_WINE_VINEGAR_BOTTLE);
        bottle(ModFluids.OLIVE_OIL_STILL, ModItems.OLIVE_OIL_BOTTLE);
        bottle(ModFluids.APPLE_JUICE_STILL, ModItems.APPLE_JUICE_BOTTLE);
        storageOnly(ModFluids.GOLDEN_APPLE_JUICE, ModItems.GOLDEN_APPLE_JUICE_BUCKET, ModItems.GOLDEN_APPLE_JUICE_BOTTLE);
        storageOnly(ModFluids.GRAPE_JUICE, ModItems.GRAPE_JUICE_BUCKET, ModItems.GRAPE_JUICE_BOTTLE);
        storageOnly(ModFluids.WHITE_GRAPE_JUICE, ModItems.WHITE_GRAPE_JUICE_BUCKET, ModItems.WHITE_GRAPE_JUICE_BOTTLE);
        MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class, NeoForgeFluidItemContainers::attach);
    }

    private static void storageOnly(Fluid fluid, Item fullBucket, Item fullBottle) {
        full(new Portion(fullBucket, Items.BUCKET, fluid, 1000));
        bottle(fluid, fullBottle);
    }

    private static void bottle(Fluid fluid, Item item) {
        Portion portion = new Portion(item, Items.GLASS_BOTTLE, fluid, 250);
        BOTTLES.put(fluid, portion);
        full(portion);
    }

    private static void full(Portion portion) {
        FULL.put(portion.full(), portion);
    }

    private static void attach(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        Portion portion = FULL.get(stack.getItem());
        if (portion == null && !stack.is(Items.GLASS_BOTTLE)) return;
        var handler = LazyOptional.<IFluidHandlerItem>of(() ->
                new FixedContainer(stack, portion, portion == null ? 250 : portion.amount()));
        event.addCapability(new ResourceLocation("italiansdelight", "fixed_fluid_container"),
                new ICapabilityProvider() {
                    @Override public <T> @NotNull LazyOptional<T> getCapability(
                            @NotNull Capability<T> capability, @Nullable Direction side) {
                        return capability == ForgeCapabilities.FLUID_HANDLER_ITEM ? handler.cast() : LazyOptional.empty();
                    }
                });
        event.addListener(handler::invalidate);
    }

    private static final class FixedContainer implements IFluidHandlerItem {
        private ItemStack container;
        private Portion portion;
        private final int capacity;

        private FixedContainer(ItemStack container, Portion portion, int capacity) {
            this.container = container;
            this.portion = portion;
            this.capacity = capacity;
        }

        @Override public ItemStack getContainer() { return container; }
        @Override public int getTanks() { return 1; }
        @Override public int getTankCapacity(int tank) { return capacity; }
        @Override public FluidStack getFluidInTank(int tank) {
            return portion == null ? FluidStack.EMPTY : new FluidStack(portion.fluid(), portion.amount());
        }
        @Override public boolean isFluidValid(int tank, FluidStack fluid) {
            return capacity == 250 && !fluid.isEmpty() && !fluid.hasTag()
                && BOTTLES.containsKey(fluid.getFluid());
        }
        @Override public int fill(FluidStack fluid, FluidAction action) {
            if (container.getCount() != 1 || portion != null || fluid.getAmount() < capacity
                || !isFluidValid(0, fluid)) return 0;
            Portion next = BOTTLES.get(fluid.getFluid());
            if (action.execute()) {
                container = new ItemStack(next.full());
                portion = next;
            }
            return capacity;
        }
        @Override public FluidStack drain(FluidStack fluid, FluidAction action) {
            if (fluid.isEmpty() || !fluid.isFluidEqual(getFluidInTank(0)))
                return FluidStack.EMPTY;
            return drain(fluid.getAmount(), action);
        }
        @Override public FluidStack drain(int amount, FluidAction action) {
            if (container.getCount() != 1 || portion == null || amount < portion.amount())
                return FluidStack.EMPTY;
            FluidStack result = getFluidInTank(0);
            if (action.execute()) {
                container = new ItemStack(portion.empty());
                portion = null;
            }
            return result;
        }
    }
}
