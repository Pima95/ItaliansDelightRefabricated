package dev.italiansdelight.common.item;

import java.util.List;

import dev.italiansdelight.common.pizza.PizzaPeelCargo;
import dev.italiansdelight.common.pizza.PizzaDisplayNames;
import dev.italiansdelight.common.registry.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.item.SkilletItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Reusable, nonstackable pizza transport tool.
 *
 * <p>When empty, the peel uses the EXACT combat attribute definition of
 * Farmer's Delight Refabricated 26.2's Skillet (iron material, 5 attack
 * damage before the material bonus, -3.1 attack speed, +1 knockback).
 * When carrying a pizza it has NONE of those modifiers. This item deliberately
 * has no durability or skillet cooking/flip abilities.
 */
public final class PizzaPeelItem extends Item {
    public static final ItemAttributeModifiers EMPTY_PEEL_WEAPON_ATTRIBUTES =
            SkilletItem.createAttributes(SkilletItem.SKILLET_TIER, 5.0F, -3.1F);

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            private dev.italiansdelight.client.render.PizzaPeelItemModel.Renderer renderer;
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new dev.italiansdelight.client.render.PizzaPeelItemModel.Renderer();
                return renderer;
            }
        });
    }

    public PizzaPeelItem(Properties properties) {
        super(properties);
    }

    /**
     * Call immediately after every cargo change, including failed transactions.
     * Attribute components, just like peel_cargo, are synced/persisted on the
     * real ItemStack; the main-hand stats change without replacing the item.
     *
     * <p>Do NOT remove ATTRIBUTE_MODIFIERS on unload: removing a prototype
     * component can leave no modifiers at all. Explicitly restore the same
     * attributes as the registered empty peel.
     */
    public static void setCargo(ItemStack peel, @Nullable PizzaPeelCargo cargo) {
        if (cargo == null) {
            peel.remove(ModDataComponents.PEEL_CARGO);
        } else {
            peel.set(ModDataComponents.PEEL_CARGO, cargo);
        }
        syncCombatAttributes(peel);
    }

    /** Also repairs older, pre-weapon pizza peels loaded from saved inventories. */
    public static void syncCombatAttributes(ItemStack peel) {
        ItemAttributeModifiers expected = peel.has(ModDataComponents.PEEL_CARGO)
                ? ItemAttributeModifiers.EMPTY : EMPTY_PEEL_WEAPON_ATTRIBUTES;
        if (!expected.equals(peel.get(DataComponents.ATTRIBUTE_MODIFIERS))) {
            peel.set(DataComponents.ATTRIBUTE_MODIFIERS, expected);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
        if (!level.isClientSide) syncCombatAttributes(stack);
        super.inventoryTick(stack, level, owner, slot, selected);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                List<Component> tooltip,
                                TooltipFlag type) {
        super.appendHoverText(stack, context, tooltip, type);
        PizzaPeelCargo cargo = stack.get(ModDataComponents.PEEL_CARGO);
        if (cargo == null) {
            tooltip.add(Component.translatable("item.italiansdelight.pizza_peel.empty")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.translatable("item.italiansdelight.pizza_peel.loaded",
                cargo.pizza().getHoverName()).withStyle(ChatFormatting.GRAY));
    }
}
