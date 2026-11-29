package dev.italiansdelight.common.fluid;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

/** Native Forge fluid capabilities and inventory-safe hand transfers. */
public final class FluidTransferBridge {
    private FluidTransferBridge() {}

    private static net.minecraft.world.item.ItemStack single(Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand).copy();
        stack.setCount(1);
        return stack;
    }

    public static IFluidHandlerItem itemStorage(Player player, InteractionHand hand) {
        // Capabilities for stackable containers must be queried on one item.
        return FluidUtil.getFluidHandler(single(player, hand)).orElse(null);
    }

    public static boolean transfer(Player player, InteractionHand hand, CompatibleFluidTank tank) {
        if (itemStorage(player, hand) == null) return false;
        FluidStack source = heldSource(player, hand);
        if (!source.isEmpty() && (source.getFluid() == Fluids.LAVA || source.getFluid() == Fluids.FLOWING_LAVA)) return false;
        // A vanilla bucket or fixed bottle cannot encode arbitrary fluid components.
        if (tank.currentVariant().hasTag() &&
            (player.getItemInHand(hand).is(Items.BUCKET) ||
             player.getItemInHand(hand).is(Items.GLASS_BOTTLE))) return false;
        return FluidUtil.interactWithFluidHandler(player, hand, tank);
    }

    public static FluidStack heldSource(Player player, InteractionHand hand) {
        IFluidHandlerItem handler = itemStorage(player, hand);
        if (handler == null) return FluidStack.EMPTY;
        for (int i = 0; i < handler.getTanks(); i++) {
            FluidStack fluid = handler.getFluidInTank(i);
            if (!fluid.isEmpty() && fluid.getAmount() >= 250) return fluid.copy();
        }
        return FluidStack.EMPTY;
    }
}
