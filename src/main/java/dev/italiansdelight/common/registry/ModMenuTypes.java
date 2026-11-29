package dev.italiansdelight.common.registry;

import dev.italiansdelight.common.block.entity.container.CheeseVatMenu;
import dev.italiansdelight.common.block.entity.container.BrewingBarrelMenu;
import dev.italiansdelight.common.block.entity.container.PizzaOvenMenu;

import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/**
 * Registry for menu types used to synchronize server containers and client screens.
 */

public final class ModMenuTypes {

    private ModMenuTypes() {
    }

    public static MenuType<BrewingBarrelMenu> BREWING_BARREL;

    public static MenuType<CheeseVatMenu> CHEESE_VAT;

    /**
     * Custom menu prevents Minecraft from constructing FurnaceScreen and
     * its unrelated vanilla recipe book, while keeping the same three slots.
     */
    public static MenuType<PizzaOvenMenu> PIZZA_OVEN;

    private static <T extends AbstractContainerMenu> MenuType<T> register(
        RegisterEvent.RegisterHelper<MenuType<?>> helper, String name,
        MenuType.MenuSupplier<T> constructor
    ) {
        MenuType<T> menu = new MenuType<>(constructor, FeatureFlags.DEFAULT_FLAGS);
        helper.register(ModRegistries.id(name), menu);
        return menu;
    }

    public static void onRegister(RegisterEvent event) {
        event.register(Registries.MENU, helper -> {
            BREWING_BARREL = register(helper, "brewing_barrel", BrewingBarrelMenu::new);
            CHEESE_VAT = register(helper, "cheese_vat", CheeseVatMenu::new);
            PIZZA_OVEN = register(helper, "pizza_oven", PizzaOvenMenu::new);
        });
    }
}
