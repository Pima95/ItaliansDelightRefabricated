package dev.italiansdelight.common.advancement;

import dev.italiansdelight.common.pizza.PizzaDisplayNames;
import dev.italiansdelight.common.pizza.PizzaItemData;
import dev.italiansdelight.common.pizza.PizzaSliceData;
import dev.italiansdelight.common.registry.ModDataComponents;
import dev.italiansdelight.common.registry.ModItems;
import dev.italiansdelight.common.registry.ModRegistries;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Server-side criteria for component values or actions not represented by vanilla triggers. */
public final class AdvancementEvents {
    private AdvancementEvents() {}

    public static void award(ServerPlayer player, String path, String criterion) {
        var advancement = player.level().getServer().getAdvancements().get(ModRegistries.id(path));
        if (advancement != null) player.getAdvancements().award(advancement, criterion);
    }

    public static void inventoryChanged(ServerPlayer player, ItemStack stack) {
        if (stack.is(ModItems.COOKED_PIZZA)) {
            PizzaItemData data = stack.get(ModDataComponents.PIZZA_CONTENTS);
            if (data == null) return;
            String preset = PizzaDisplayNames.wholePresetId(data);
            if (preset != null) {
                award(player, "pizza/italian_pizzeria", preset);
                if ("margherita".equals(preset)) award(player, "pizza/simple_margherita", "margherita");
            } else {
                Set<PizzaSliceData> quarters = new HashSet<>();
                for (int q = 0; q < 4; q++) quarters.add(PizzaSliceData.fromPizza(data, q));
                if (quarters.size() == 4) award(player, "pizza/four_flavors", "mixed");
            }
        } else if (stack.is(ModItems.PIZZA_SLICE)) {
            PizzaSliceData slice = stack.get(ModDataComponents.PIZZA_SLICE_CONTENTS);
            if (slice != null) {
                String preset = PizzaDisplayNames.slicePresetId(slice);
                if (preset != null) award(player, "pizza/italian_pizzeria", preset);
            }
        } else if (stack.is(ModItems.WINE_BOTTLE) || stack.is(ModItems.WINE_BUCKET)
                || stack.is(ModItems.WHITE_WINE_BOTTLE) || stack.is(ModItems.WHITE_WINE_BUCKET)
                || stack.is(ModItems.CHERRY_WINE_BOTTLE) || stack.is(ModItems.CHERRY_WINE_BUCKET)) {
            if (stack.getOrDefault(ModDataComponents.WINE_QUALITY, 0) >= 75) {
                award(player, "beverages/exceptional_vintage", "quality");
            }
        }
    }

    public static void pizzaPlaced(ServerPlayer player) {
        award(player, "table/everyone_to_the_table", "place_dish");
        award(player, "table/tracking/cooked_pizza", "placed");
    }
}
