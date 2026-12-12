package dev.italiansdelight.client.creative;

import dev.italiansdelight.common.registry.ModBlocks;
import dev.italiansdelight.common.registry.ModItems;
import dev.italiansdelight.common.registry.ModRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

/** Flat, ordered filters; icons are existing items, not inventory slots. */
public enum CreativeCategory {
    ALL("all", () -> ModItems.PIZZA_PEEL),
    BLOCKS("blocks", () -> ModBlocks.CHEESE_VAT),
    NATURE("nature", () -> ModBlocks.OLIVE_SAPLING),
    FOOD("food", () -> ModItems.MOZZARELLA_SALAD),
    INGREDIENTS("ingredients", () -> ModItems.RAGU),
    CHEESES("cheeses", () -> ModItems.PARMIGIANO_REGGIANO),
    MEATS("meats", () -> ModItems.SALAME),
    PIZZAS("pizzas", () -> ModItems.COOKED_PIZZA),
    PASTA("pasta", () -> ModItems.PASTA_ALLA_CARBONARA),
    RISOTTOS("risottos", () -> ModItems.RISOTTO_WITH_MUSHROOM),
    MAINS("mains", () -> ModBlocks.FRITTATA_DI_PATATE),
    APPETIZERS("appetizers", () -> ModBlocks.MIXED_BOARD),
    STREET_FOOD("street_food", () -> ModItems.BAKED_PANZEROTTO),
    DESSERTS("desserts", () -> ModBlocks.PANETTONE),
    DRINKS("drinks", () -> ModItems.GRAPE_JUICE_BOTTLE),
    PLACEABLE("placeable", () -> ModBlocks.LASAGNA);

    private final String id;
    private final TagKey<Item> tag;
    private final Supplier<ItemLike> icon;

    CreativeCategory(String id, Supplier<ItemLike> icon) {
        this.id = id;
        this.icon = icon;
        this.tag = TagKey.create(Registries.ITEM, ModRegistries.id("creative/" + id));
    }

    public Component label() {
        return Component.translatable("creative.italiansdelight.filter." + id);
    }

    public ItemStack icon() {
        return new ItemStack(icon.get());
    }

    public List<ItemStack> filter(Collection<ItemStack> catalog) {
        List<ItemStack> result = new ArrayList<>();
        for (ItemStack stack : catalog) {
            if (this == ALL || stack.is(tag)) {
                // Preserve data-bearing pizzas, ordering and every wood variant.
                result.add(stack.copy());
            }
        }
        return result;
    }
}
