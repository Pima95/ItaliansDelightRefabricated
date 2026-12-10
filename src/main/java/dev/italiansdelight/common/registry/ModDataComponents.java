package dev.italiansdelight.common.registry;

import com.mojang.serialization.Codec;
import dev.italiansdelight.ItaliansDelight;
import dev.italiansdelight.common.pizza.PizzaItemData;
import dev.italiansdelight.common.pizza.PizzaSliceData;
import dev.italiansdelight.common.pizza.PizzaPeelCargo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import java.util.Objects;
import java.util.function.Supplier;

/** Typed legacy item NBT. The full codec payload is persisted and synchronized by ItemStack. */
public final class ModDataComponents {
    private ModDataComponents() {}
    private static final String ROOT = "italiansdelight";

    public record Key<T>(String name, Codec<T> codec, Supplier<T> defaultValue) {}
    public static final Key<PizzaItemData> PIZZA_CONTENTS =
            new Key<>("pizza_contents", PizzaItemData.CODEC, PizzaItemData::empty);
    public static final Key<PizzaSliceData> PIZZA_SLICE_CONTENTS =
            new Key<>("pizza_slice_contents", PizzaSliceData.CODEC, PizzaSliceData::empty);
    public static final Key<PizzaPeelCargo> PEEL_CARGO =
            new Key<>("peel_cargo", PizzaPeelCargo.CODEC, () -> null);
    public static final Key<Integer> WINE_QUALITY =
            new Key<>("wine_quality", Codec.intRange(0, 100), () -> 0);

    private static boolean supports(ItemStack stack, Key<?> key) {
        if (stack.isEmpty()) return false;
        if (key == PIZZA_CONTENTS) return stack.is(ModItems.RAW_PIZZA) || stack.is(ModItems.COOKED_PIZZA);
        if (key == PIZZA_SLICE_CONTENTS) return stack.is(ModItems.PIZZA_SLICE);
        if (key == PEEL_CARGO) return stack.is(ModItems.PIZZA_PEEL);
        if (key == WINE_QUALITY) return stack.getItem() instanceof dev.italiansdelight.common.item.WineBottleItem;
        return false;
    }

    public static <T> T get(ItemStack stack, Key<T> key) {
        CompoundTag root = stack.getTagElement(ROOT);
        if (root == null || !root.contains(key.name())) return supports(stack, key) ? key.defaultValue().get() : null;
        // A malformed saved value is not a blank pizza. Refuse to decode it.
        try {
            return key.codec().parse(NbtOps.INSTANCE, root.get(key.name())).result().orElse(null);
        } catch (RuntimeException ex) {
            ItaliansDelight.LOGGER.warn("Invalid item NBT key {}", key.name(), ex);
            return null;
        }
    }

    public static <T> T getOrDefault(ItemStack stack, Key<T> key, T fallback) {
        T value = get(stack, key);
        return value == null ? fallback : value;
    }

    public static boolean has(ItemStack stack, Key<?> key) {
        return get(stack, key) != null;
    }

    public static <T> void set(ItemStack stack, Key<T> key, T value) {
        Objects.requireNonNull(value, "value");
        Tag encoded = key.codec().encodeStart(NbtOps.INSTANCE, value)
                .getOrThrow(false, message -> ItaliansDelight.LOGGER.error("Cannot encode {}: {}", key.name(), message));
        stack.getOrCreateTagElement(ROOT).put(key.name(), encoded);
    }

    public static void remove(ItemStack stack, Key<?> key) {
        CompoundTag root = stack.getTagElement(ROOT);
        if (root == null) return;
        root.remove(key.name());
        if (root.isEmpty()) stack.removeTagKey(ROOT);
    }

    public static int stackHash(ItemStack stack) {
        return Objects.hash(stack.getItem(), stack.getCount(), stack.getTag());
    }
}
