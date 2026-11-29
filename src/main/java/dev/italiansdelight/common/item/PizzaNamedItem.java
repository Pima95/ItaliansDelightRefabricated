package dev.italiansdelight.common.item;

import java.util.List;

import dev.italiansdelight.common.pizza.PizzaDisplayNames;
import dev.italiansdelight.common.pizza.PizzaItemData;
import dev.italiansdelight.common.pizza.PizzaSliceData;
import dev.italiansdelight.common.pizza.PizzaSliceFactory;
import dev.italiansdelight.common.registry.ModDataComponents;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import org.jetbrains.annotations.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.utility.TextUtils;

/**
 * A single item ID per pizza state (raw, baked, or slice), with data-driven
 * names and tooltips. Gameplay/food behavior remains owned by the old items.
 * The optional slice effect tooltip is delegated to Farmer's Delight so
 * it displays the actual saved Consumable's effect and localized duration.
 */
public final class PizzaNamedItem extends Item {
    private final boolean slice;

    public PizzaNamedItem(Properties properties, boolean slice) {
        super(properties);
        this.slice = slice;
    }

    @Override
    public void inventoryTick(
            ItemStack stack, Level level, Entity owner, int slot, boolean selected
    ) {
        if (slice && !level.isClientSide) {
            PizzaSliceFactory.refreshSavedSlice(stack);
        }
        super.inventoryTick(stack, level, owner, slot, selected);
    }

    @Override
    public net.minecraft.world.food.FoodProperties getFoodProperties(ItemStack stack,
            @Nullable net.minecraft.world.entity.LivingEntity entity) {
        PizzaSliceData data = slice ? ModDataComponents.get(stack, ModDataComponents.PIZZA_SLICE_CONTENTS) : null;
        return data == null ? super.getFoodProperties(stack, entity) : PizzaSliceFactory.foodFor(data);
    }

    @Override
    public Component getName(ItemStack stack) {
        if (slice) {
            PizzaSliceData data = ModDataComponents.get(stack, ModDataComponents.PIZZA_SLICE_CONTENTS);
            return data == null ? super.getName(stack) : PizzaDisplayNames.sliceName(data);
        }
        PizzaItemData data = ModDataComponents.get(stack, ModDataComponents.PIZZA_CONTENTS);
        return data == null ? super.getName(stack) : PizzaDisplayNames.wholeName(data);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag type
    ) {
        super.appendHoverText(stack, level, tooltip, type);
        if (slice) {
            PizzaSliceData data = ModDataComponents.get(stack, ModDataComponents.PIZZA_SLICE_CONTENTS);
            if (data != null) {
                PizzaDisplayNames.appendSliceTooltip(data, tooltip::add);
            }
            // Match Farmer's Delight ConsumableItem: use the actual saved
            // Consumable for localized effect name, color and duration.
            // In particular, no tooltip is added for Bianca/Rossa (no effect).
            if (Configuration.ENABLE_FOOD_EFFECT_TOOLTIP.get()) {
                TextUtils.addFoodEffectTooltip(stack, tooltip, 1.0F);
            }
        } else {
            PizzaItemData data = ModDataComponents.get(stack, ModDataComponents.PIZZA_CONTENTS);
            if (data != null) {
                PizzaDisplayNames.appendWholeTooltip(data, tooltip::add);
            }
        }
    }
}
