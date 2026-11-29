package dev.italiansdelight.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.core.Direction;
import net.minecraft.world.item.HangingSignItem;

/**
 * Sign items deliberately own one ID for ground+wall and ceiling+wall.
 * Register after ModBlocks initializes the corresponding four block types.
 */
public final class ModSigns {
    private ModSigns() {}

    public static final ResourceKey<Item> OLIVE_SIGN_KEY =
        ResourceKey.create(Registries.ITEM, ModRegistries.id("olive_sign"));
    public static Item OLIVE_SIGN;

    public static final ResourceKey<Item> OLIVE_HANGING_SIGN_KEY =
        ResourceKey.create(Registries.ITEM, ModRegistries.id("olive_hanging_sign"));
    public static Item OLIVE_HANGING_SIGN;

    public static final ResourceKey<Item> ALMOND_SIGN_KEY =
        ResourceKey.create(Registries.ITEM, ModRegistries.id("almond_sign"));
    public static Item ALMOND_SIGN;

    public static final ResourceKey<Item> ALMOND_HANGING_SIGN_KEY =
        ResourceKey.create(Registries.ITEM, ModRegistries.id("almond_hanging_sign"));
    public static Item ALMOND_HANGING_SIGN;


    // Both signs place their standing/wall counterparts with one inventory item.
    public static final ResourceKey<Item> FRUIT_CHERRY_SIGN_KEY =
        ResourceKey.create(Registries.ITEM, ModRegistries.id("fruit_cherry_sign"));
    public static Item FRUIT_CHERRY_SIGN;

    public static final ResourceKey<Item> FRUIT_CHERRY_HANGING_SIGN_KEY =
        ResourceKey.create(Registries.ITEM, ModRegistries.id("fruit_cherry_hanging_sign"));
    public static Item FRUIT_CHERRY_HANGING_SIGN;


    private static Item register(RegisterEvent.RegisterHelper<Item> helper, ResourceKey<Item> key, Item item) {
        helper.register(key.location(), item);
        return item;
    }

    public static void onRegister(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> {
            OLIVE_SIGN = register(helper, OLIVE_SIGN_KEY,
                    new StandingAndWallBlockItem(ModBlocks.OLIVE_SIGN, ModBlocks.OLIVE_WALL_SIGN, new Item.Properties().stacksTo(16), Direction.DOWN)
                );
            OLIVE_HANGING_SIGN = register(helper, OLIVE_HANGING_SIGN_KEY,
                    new HangingSignItem(ModBlocks.OLIVE_HANGING_SIGN,
                        ModBlocks.OLIVE_WALL_HANGING_SIGN,
                        new Item.Properties().stacksTo(16))
                );
            ALMOND_SIGN = register(helper, ALMOND_SIGN_KEY,
                    new StandingAndWallBlockItem(ModBlocks.ALMOND_SIGN, ModBlocks.ALMOND_WALL_SIGN, new Item.Properties().stacksTo(16), Direction.DOWN)
                );
            ALMOND_HANGING_SIGN = register(helper, ALMOND_HANGING_SIGN_KEY,
                    new HangingSignItem(ModBlocks.ALMOND_HANGING_SIGN,
                        ModBlocks.ALMOND_WALL_HANGING_SIGN,
                        new Item.Properties().stacksTo(16))
                );
            FRUIT_CHERRY_SIGN = register(helper, FRUIT_CHERRY_SIGN_KEY,
                    new StandingAndWallBlockItem(ModBlocks.FRUIT_CHERRY_SIGN, ModBlocks.FRUIT_CHERRY_WALL_SIGN, new Item.Properties().stacksTo(16), Direction.DOWN)
                );
            FRUIT_CHERRY_HANGING_SIGN = register(helper, FRUIT_CHERRY_HANGING_SIGN_KEY,
                    new HangingSignItem(ModBlocks.FRUIT_CHERRY_HANGING_SIGN,
                        ModBlocks.FRUIT_CHERRY_WALL_HANGING_SIGN,
                        new Item.Properties().stacksTo(16))
                );
        });
    }
}
