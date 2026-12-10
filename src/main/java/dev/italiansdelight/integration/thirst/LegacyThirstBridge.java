package dev.italiansdelight.integration.thirst;

import dev.ghen.thirst.foundation.common.event.RegisterThirstValueEvent;
import dev.italiansdelight.common.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;

/** Native 1.20.1 Thirst Was Taken event; loaded only when the optional mod is present. */
public final class LegacyThirstBridge {
    private LegacyThirstBridge() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(LegacyThirstBridge::registerDrinks);
    }

    private static void registerDrinks(RegisterThirstValueEvent event) {
        for (Item juice : new Item[]{ModItems.APPLE_JUICE_BOTTLE, ModItems.GOLDEN_APPLE_JUICE_BOTTLE,
                ModItems.GRAPE_JUICE_BOTTLE, ModItems.WHITE_GRAPE_JUICE_BOTTLE, ModItems.CHERRY_JUICE_BOTTLE})
            event.addDrink(juice, 6, 4);
        for (Item milk : new Item[]{ModItems.SHEEP_MILK_BOTTLE, ModItems.SHEEP_MILK_BUCKET, ModItems.HOT_CHOCOLATE})
            event.addDrink(milk, 4, 0);
        for (Item wine : new Item[]{ModItems.WINE_BOTTLE, ModItems.WHITE_WINE_BOTTLE,
                ModItems.CHERRY_WINE_BOTTLE, ModItems.MEAD_BOTTLE, ModItems.CIDER_BOTTLE})
            event.addDrink(wine, 2, 0);
        // Explicit zero prevents keyword-based fallback hydration from oil.
        event.addDrink(ModItems.OLIVE_OIL_BOTTLE, 0, 0);
    }
}
