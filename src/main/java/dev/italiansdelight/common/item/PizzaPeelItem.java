package dev.italiansdelight.common.item;

import java.util.List;

import dev.italiansdelight.common.pizza.PizzaPeelCargo;
import dev.italiansdelight.common.pizza.PizzaDisplayNames;
import dev.italiansdelight.common.registry.ModDataComponents;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Tiers;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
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
    public static final Multimap<Attribute, AttributeModifier> EMPTY_PEEL_WEAPON_ATTRIBUTES =
            ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID,
                        "Tool modifier", 5.0F + Tiers.IRON.getAttackDamageBonus(), AttributeModifier.Operation.ADDITION))
                .put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID,
                        "Tool modifier", -3.1F, AttributeModifier.Operation.ADDITION))
                .put(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(
                        UUID.fromString("e56350e0-8756-464d-92f9-54289ab41e0a"),
                        "Tool modifier", 1.0, AttributeModifier.Operation.ADDITION))
                .build();


    public PizzaPeelItem(Properties properties) {
        super(properties);
    }

    public static void setCargo(ItemStack peel, @Nullable PizzaPeelCargo cargo) {
        if (cargo == null) ModDataComponents.remove(peel, ModDataComponents.PEEL_CARGO);
        else ModDataComponents.set(peel, ModDataComponents.PEEL_CARGO, cargo);
        syncCombatAttributes(peel);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? EMPTY_PEEL_WEAPON_ATTRIBUTES : super.getDefaultAttributeModifiers(slot);
    }

    public static void syncCombatAttributes(ItemStack peel) {
        var root = peel.getTagElement("italiansdelight");
        boolean loaded = root != null && root.contains("peel_cargo");
        if (loaded) {
            peel.getOrCreateTag().put("AttributeModifiers", new net.minecraft.nbt.ListTag());
        } else {
            peel.removeTagKey("AttributeModifiers");
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
        if (!level.isClientSide) syncCombatAttributes(stack);
        super.inventoryTick(stack, level, owner, slot, selected);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip,
                                TooltipFlag type) {
        super.appendHoverText(stack, level, tooltip, type);
        PizzaPeelCargo cargo = ModDataComponents.get(stack, ModDataComponents.PEEL_CARGO);
        if (cargo == null) {
            tooltip.add(Component.translatable("item.italiansdelight.pizza_peel.empty")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.translatable("item.italiansdelight.pizza_peel.loaded",
                cargo.pizza().getHoverName()).withStyle(ChatFormatting.GRAY));
    }
}
