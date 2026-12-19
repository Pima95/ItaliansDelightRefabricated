package dev.italiansdelight.common.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;

/**
 * Vanilla-style Olive Boat and Chest Boat. Both are actual vehicle entities,
 * not decorative inventory items, and reuse the approved entity PNGs.
 *
 * Using lazy item suppliers avoids static entity<->item registration cycles.
 */
public final class ModBoats {
    private ModBoats() {}

    public static final ResourceKey<EntityType<?>> OLIVE_BOAT_ENTITY_KEY =
        ResourceKey.create(BuiltInRegistries.ENTITY_TYPE.key(), ModRegistries.id("olive_boat"));
    public static final ResourceKey<EntityType<?>> OLIVE_CHEST_BOAT_ENTITY_KEY =
        ResourceKey.create(BuiltInRegistries.ENTITY_TYPE.key(), ModRegistries.id("olive_chest_boat"));

    public static final EntityType<Boat> OLIVE_BOAT_ENTITY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        OLIVE_BOAT_ENTITY_KEY,
        EntityType.Builder.<Boat>of(
            (type, level) -> new Boat(type, level, ModBoats::getOliveBoatItem),
            MobCategory.MISC
        ).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F)
            .clientTrackingRange(10).build(OLIVE_BOAT_ENTITY_KEY)
    );

    public static final EntityType<ChestBoat> OLIVE_CHEST_BOAT_ENTITY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        OLIVE_CHEST_BOAT_ENTITY_KEY,
        EntityType.Builder.<ChestBoat>of(
            (type, level) -> new ChestBoat(type, level, ModBoats::getOliveChestBoatItem),
            MobCategory.MISC
        ).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F)
            .clientTrackingRange(10).build(OLIVE_CHEST_BOAT_ENTITY_KEY)
    );

    public static final ResourceKey<Item> OLIVE_BOAT_ITEM_KEY =
        ResourceKey.create(BuiltInRegistries.ITEM.key(), ModRegistries.id("olive_boat"));
    public static final Item OLIVE_BOAT_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        OLIVE_BOAT_ITEM_KEY,
        new BoatItem(new Item.Properties().spawns(OLIVE_BOAT_ENTITY).stacksTo(1).setId(OLIVE_BOAT_ITEM_KEY))
    );

    public static final ResourceKey<Item> OLIVE_CHEST_BOAT_ITEM_KEY =
        ResourceKey.create(BuiltInRegistries.ITEM.key(), ModRegistries.id("olive_chest_boat"));
    public static final Item OLIVE_CHEST_BOAT_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        OLIVE_CHEST_BOAT_ITEM_KEY,
        new BoatItem(new Item.Properties().spawns(OLIVE_CHEST_BOAT_ENTITY).stacksTo(1).setId(OLIVE_CHEST_BOAT_ITEM_KEY))
    );

    // Lazy getters avoid illegal Java static forward references while retaining
    // the correct boat items for damage drops and entity persistence.
    private static Item getOliveBoatItem() { return OLIVE_BOAT_ITEM; }
    private static Item getOliveChestBoatItem() { return OLIVE_CHEST_BOAT_ITEM; }

    public static final ResourceKey<EntityType<?>> ALMOND_BOAT_ENTITY_KEY =
        ResourceKey.create(BuiltInRegistries.ENTITY_TYPE.key(), ModRegistries.id("almond_boat"));
    public static final ResourceKey<EntityType<?>> ALMOND_CHEST_BOAT_ENTITY_KEY =
        ResourceKey.create(BuiltInRegistries.ENTITY_TYPE.key(), ModRegistries.id("almond_chest_boat"));

    public static final EntityType<Boat> ALMOND_BOAT_ENTITY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        ALMOND_BOAT_ENTITY_KEY,
        EntityType.Builder.<Boat>of(
            (type, level) -> new Boat(type, level, ModBoats::getAlmondBoatItem),
            MobCategory.MISC
        ).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F)
            .clientTrackingRange(10).build(ALMOND_BOAT_ENTITY_KEY)
    );

    public static final EntityType<ChestBoat> ALMOND_CHEST_BOAT_ENTITY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        ALMOND_CHEST_BOAT_ENTITY_KEY,
        EntityType.Builder.<ChestBoat>of(
            (type, level) -> new ChestBoat(type, level, ModBoats::getAlmondChestBoatItem),
            MobCategory.MISC
        ).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F)
            .clientTrackingRange(10).build(ALMOND_CHEST_BOAT_ENTITY_KEY)
    );

    public static final ResourceKey<Item> ALMOND_BOAT_ITEM_KEY =
        ResourceKey.create(BuiltInRegistries.ITEM.key(), ModRegistries.id("almond_boat"));
    public static final Item ALMOND_BOAT_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        ALMOND_BOAT_ITEM_KEY,
        new BoatItem(new Item.Properties().spawns(ALMOND_BOAT_ENTITY).stacksTo(1).setId(ALMOND_BOAT_ITEM_KEY))
    );

    public static final ResourceKey<Item> ALMOND_CHEST_BOAT_ITEM_KEY =
        ResourceKey.create(BuiltInRegistries.ITEM.key(), ModRegistries.id("almond_chest_boat"));
    public static final Item ALMOND_CHEST_BOAT_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        ALMOND_CHEST_BOAT_ITEM_KEY,
        new BoatItem(new Item.Properties().spawns(ALMOND_CHEST_BOAT_ENTITY).stacksTo(1).setId(ALMOND_CHEST_BOAT_ITEM_KEY))
    );

    // Lazy getters avoid illegal Java static forward references while retaining
    // the correct boat items for damage drops and entity persistence.
    private static Item getAlmondBoatItem() { return ALMOND_BOAT_ITEM; }
    private static Item getAlmondChestBoatItem() { return ALMOND_CHEST_BOAT_ITEM; }


    public static final ResourceKey<EntityType<?>> FRUIT_CHERRY_BOAT_ENTITY_KEY =
        ResourceKey.create(BuiltInRegistries.ENTITY_TYPE.key(), ModRegistries.id("fruit_cherry_boat"));
    public static final ResourceKey<EntityType<?>> FRUIT_CHERRY_CHEST_BOAT_ENTITY_KEY =
        ResourceKey.create(BuiltInRegistries.ENTITY_TYPE.key(), ModRegistries.id("fruit_cherry_chest_boat"));

    public static final EntityType<Boat> FRUIT_CHERRY_BOAT_ENTITY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        FRUIT_CHERRY_BOAT_ENTITY_KEY,
        EntityType.Builder.<Boat>of(
            (type, level) -> new Boat(type, level, ModBoats::getFruitCherryBoatItem),
            MobCategory.MISC
        ).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F)
            .clientTrackingRange(10).build(FRUIT_CHERRY_BOAT_ENTITY_KEY)
    );

    public static final EntityType<ChestBoat> FRUIT_CHERRY_CHEST_BOAT_ENTITY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        FRUIT_CHERRY_CHEST_BOAT_ENTITY_KEY,
        EntityType.Builder.<ChestBoat>of(
            (type, level) -> new ChestBoat(type, level, ModBoats::getFruitCherryChestBoatItem),
            MobCategory.MISC
        ).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F)
            .clientTrackingRange(10).build(FRUIT_CHERRY_CHEST_BOAT_ENTITY_KEY)
    );

    public static final ResourceKey<Item> FRUIT_CHERRY_BOAT_ITEM_KEY =
        ResourceKey.create(BuiltInRegistries.ITEM.key(), ModRegistries.id("fruit_cherry_boat"));
    public static final Item FRUIT_CHERRY_BOAT_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        FRUIT_CHERRY_BOAT_ITEM_KEY,
        new BoatItem(new Item.Properties().spawns(FRUIT_CHERRY_BOAT_ENTITY).stacksTo(1).setId(FRUIT_CHERRY_BOAT_ITEM_KEY))
    );

    public static final ResourceKey<Item> FRUIT_CHERRY_CHEST_BOAT_ITEM_KEY =
        ResourceKey.create(BuiltInRegistries.ITEM.key(), ModRegistries.id("fruit_cherry_chest_boat"));
    public static final Item FRUIT_CHERRY_CHEST_BOAT_ITEM = Registry.register(
        BuiltInRegistries.ITEM,
        FRUIT_CHERRY_CHEST_BOAT_ITEM_KEY,
        new BoatItem(new Item.Properties().spawns(FRUIT_CHERRY_CHEST_BOAT_ENTITY).stacksTo(1).setId(FRUIT_CHERRY_CHEST_BOAT_ITEM_KEY))
    );

    // Lazy getters avoid illegal Java static forward references while retaining
    // the correct boat items for damage drops and entity persistence.
    private static Item getFruitCherryBoatItem() { return FRUIT_CHERRY_BOAT_ITEM; }
    private static Item getFruitCherryChestBoatItem() { return FRUIT_CHERRY_CHEST_BOAT_ITEM; }


    public static void register() {
        // Force registration of boat entities and their placeable inventory items.
    }
}
