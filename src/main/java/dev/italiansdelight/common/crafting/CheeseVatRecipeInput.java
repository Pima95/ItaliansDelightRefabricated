package dev.italiansdelight.common.crafting;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** Three-slot recipe snapshot for the legacy Container recipe contract. */
public final class CheeseVatRecipeInput extends SimpleContainer {
    public CheeseVatRecipeInput(ItemStack first, ItemStack second, ItemStack third) {
        super(first.copy(), second.copy(), third.copy());
    }

    public ItemStack first() { return getItem(0); }
    public ItemStack second() { return getItem(1); }
    public ItemStack third() { return getItem(2); }
    public int size() { return getContainerSize(); }
}
