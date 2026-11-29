package dev.italiansdelight.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegisterEvent;
import dev.italiansdelight.common.item.OrchardBoatItem;
import java.util.function.Supplier;

public final class ModBoats {
    private ModBoats() {}
    public static EntityType<Boat> OLIVE_BOAT_ENTITY;
    public static EntityType<ChestBoat> OLIVE_CHEST_BOAT_ENTITY;
    public static Item OLIVE_BOAT_ITEM, OLIVE_CHEST_BOAT_ITEM;
    public static EntityType<Boat> ALMOND_BOAT_ENTITY;
    public static EntityType<ChestBoat> ALMOND_CHEST_BOAT_ENTITY;
    public static Item ALMOND_BOAT_ITEM, ALMOND_CHEST_BOAT_ITEM;
    public static EntityType<Boat> FRUIT_CHERRY_BOAT_ENTITY;
    public static EntityType<ChestBoat> FRUIT_CHERRY_CHEST_BOAT_ENTITY;
    public static Item FRUIT_CHERRY_BOAT_ITEM, FRUIT_CHERRY_CHEST_BOAT_ITEM;

    private static EntityType<Boat> boat(RegisterEvent event, String id, String wood, Supplier<Item> item) {
        return registerEntry(event, Registries.ENTITY_TYPE, ModRegistries.id(id),
            EntityType.Builder.<Boat>of((type, level) -> new Boat(type, level) {
                { setVariant(Boat.Type.OAK); }
                @Override public Item getDropItem() { return item.get(); }
            }, MobCategory.MISC).sized(1.375F, 0.5625F)
                .clientTrackingRange(10).build(id));
    }

    private static EntityType<ChestBoat> chestBoat(RegisterEvent event, String id, String wood, Supplier<Item> item) {
        return registerEntry(event, Registries.ENTITY_TYPE, ModRegistries.id(id),
            EntityType.Builder.<ChestBoat>of((type, level) -> new ChestBoat(type, level) {
                { setVariant(Boat.Type.OAK); }
                @Override public Item getDropItem() { return item.get(); }
            }, MobCategory.MISC).sized(1.375F, 0.5625F)
                .clientTrackingRange(10).build(id));
    }

    private static <T, V extends T> V registerEntry(RegisterEvent event,
            net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registry,
            net.minecraft.resources.ResourceLocation id, V value) {
        event.register(registry, id, () -> value);
        return value;
    }

    /** Forge 1.20.1 does not extend Boat.Type; the registered entity ID is the wood identity. */
    public static net.minecraft.world.level.block.Block planksFor(Boat boat, net.minecraft.world.level.block.Block fallback) {
        var type = boat.getType();
        if (type == OLIVE_BOAT_ENTITY || type == OLIVE_CHEST_BOAT_ENTITY) return ModBlocks.OLIVE_PLANKS;
        if (type == ALMOND_BOAT_ENTITY || type == ALMOND_CHEST_BOAT_ENTITY) return ModBlocks.ALMOND_PLANKS;
        if (type == FRUIT_CHERRY_BOAT_ENTITY || type == FRUIT_CHERRY_CHEST_BOAT_ENTITY) return ModBlocks.FRUIT_CHERRY_PLANKS;
        return fallback;
    }

    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.ENTITY_TYPE)) {
            OLIVE_BOAT_ENTITY = boat(event, "olive_boat", "olive", () -> OLIVE_BOAT_ITEM);
            OLIVE_CHEST_BOAT_ENTITY = chestBoat(event, "olive_chest_boat", "olive", () -> OLIVE_CHEST_BOAT_ITEM);
            ALMOND_BOAT_ENTITY = boat(event, "almond_boat", "almond", () -> ALMOND_BOAT_ITEM);
            ALMOND_CHEST_BOAT_ENTITY = chestBoat(event, "almond_chest_boat", "almond", () -> ALMOND_CHEST_BOAT_ITEM);
            FRUIT_CHERRY_BOAT_ENTITY = boat(event, "fruit_cherry_boat", "fruit_cherry", () -> FRUIT_CHERRY_BOAT_ITEM);
            FRUIT_CHERRY_CHEST_BOAT_ENTITY = chestBoat(event, "fruit_cherry_chest_boat", "fruit_cherry", () -> FRUIT_CHERRY_CHEST_BOAT_ITEM);
        }
        if (event.getRegistryKey().equals(Registries.ITEM)) {
            OLIVE_BOAT_ITEM = registerEntry(event, Registries.ITEM, ModRegistries.id("olive_boat"), new OrchardBoatItem(() -> OLIVE_BOAT_ENTITY, new Item.Properties().stacksTo(1)));
            OLIVE_CHEST_BOAT_ITEM = registerEntry(event, Registries.ITEM, ModRegistries.id("olive_chest_boat"), new OrchardBoatItem(() -> OLIVE_CHEST_BOAT_ENTITY, new Item.Properties().stacksTo(1)));
            ALMOND_BOAT_ITEM = registerEntry(event, Registries.ITEM, ModRegistries.id("almond_boat"), new OrchardBoatItem(() -> ALMOND_BOAT_ENTITY, new Item.Properties().stacksTo(1)));
            ALMOND_CHEST_BOAT_ITEM = registerEntry(event, Registries.ITEM, ModRegistries.id("almond_chest_boat"), new OrchardBoatItem(() -> ALMOND_CHEST_BOAT_ENTITY, new Item.Properties().stacksTo(1)));
            FRUIT_CHERRY_BOAT_ITEM = registerEntry(event, Registries.ITEM, ModRegistries.id("fruit_cherry_boat"), new OrchardBoatItem(() -> FRUIT_CHERRY_BOAT_ENTITY, new Item.Properties().stacksTo(1)));
            FRUIT_CHERRY_CHEST_BOAT_ITEM = registerEntry(event, Registries.ITEM, ModRegistries.id("fruit_cherry_chest_boat"), new OrchardBoatItem(() -> FRUIT_CHERRY_CHEST_BOAT_ENTITY, new Item.Properties().stacksTo(1)));
        }
    }
}
