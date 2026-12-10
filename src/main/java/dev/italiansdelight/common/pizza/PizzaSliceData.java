package dev.italiansdelight.common.pizza;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * One physical cooked pizza quarter, independent of all other quarters.
 *
 * <p>There is one record per ORIGINAL ingredient visible on that quarter,
 * not one per physical piece of its original application. Original ItemStacks
 * are retained as read-only provenance for matching/names/tooltips later:
 * baked toppings are NOT refundable as raw source items.
 */
public record PizzaSliceData(int quarter, List<Topping> toppings, boolean legacyMozzarella) {
    public static final Codec<PizzaSliceData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("quarter").forGetter(PizzaSliceData::quarter),
                    Topping.CODEC.listOf().fieldOf("toppings").forGetter(PizzaSliceData::toppings),
                    Codec.BOOL.optionalFieldOf("legacy_mozzarella", false)
                            .forGetter(PizzaSliceData::legacyMozzarella)
            ).apply(instance, PizzaSliceData::new)
    );

    public PizzaSliceData {
        if (quarter < 0 || quarter >= PizzaComposition.QUARTER_COUNT) {
            throw new IllegalArgumentException("Invalid pizza slice quarter");
        }
        toppings = List.copyOf(Objects.requireNonNull(toppings, "toppings"));
    }

    /**
     * Stacking identity is the actual flavor of this cooked slice, not the
     * world quarter where it came from or the raw source item's identity.
     * After baking, originalStack is historical provenance only: it can never
     * be refunded and isn't used by texture, nutrition, name or tooltip.
     *
     * Keep the full legacy CODEC and saved fields for old-world compatibility.
     * Vanilla's ItemStack.isSameItemSameComponents then sees identical
     * PIZZA_SLICE_CONTENTS for equivalent canonical ingredient sets, even
     * when the quarter, application order or raw/cooked/cross-mod origin differs.
     * Different flavors and the old whole-mozzarella flag stay distinct.
     */
    private Set<ResourceLocation> stackingIngredients() {
        Set<ResourceLocation> ids = new HashSet<>();
        for (Topping topping : toppings) {
            ids.add(topping.canonicalId());
        }
        return Set.copyOf(ids);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        return object instanceof PizzaSliceData other
                && legacyMozzarella == other.legacyMozzarella
                && stackingIngredients().equals(other.stackingIngredients());
    }

    @Override
    public int hashCode() {
        return Objects.hash(stackingIngredients(), legacyMozzarella);
    }

    /**
     * Canonical inventory representation for legacy NBT equality.
     * Physical quarter belongs to the placed block, never the edible stack.
     * Baked sources are not refundable: use a stable native representative
     * per canonical ingredient instead of preserving raw/cooked/custom NBT.
     * Preserve the last spread as the visible base for multi-spread pizzas.
     * The block entity still saves the actual destination quarter separately.
     */
    public PizzaSliceData inventoryForm() {
        Map<ResourceLocation, Topping> unique = new LinkedHashMap<>();
        ResourceLocation base = null;
        for (Topping topping : toppings) {
            ResourceLocation id = topping.canonicalId();
            unique.putIfAbsent(id, topping);
            if (PizzaToppingCatalog.findType(id).map(PizzaToppingType::occupiesSauceSlot).orElse(false))
                base = id;
        }
        List<ResourceLocation> ids = new ArrayList<>(unique.keySet());
        ids.sort(Comparator.comparing(ResourceLocation::toString));
        if (base != null) {
            ids.remove(base);
            ids.add(base);
        }
        List<Topping> normalized = new ArrayList<>();
        for (ResourceLocation id : ids) {
            ItemStack representative = PizzaToppingCatalog.nativeItems().entrySet().stream()
                    .filter(entry -> entry.getValue().id().equals(id))
                    .map(Map.Entry::getKey)
                    .sorted(Comparator.comparing(ResourceLocation::toString))
                    .map(BuiltInRegistries.ITEM::getOptional)
                    .flatMap(java.util.Optional::stream)
                    .map(ItemStack::new)
                    .filter(stack -> !stack.isEmpty())
                    .findFirst().orElseGet(() -> unique.get(id).originalStack());
            normalized.add(new Topping(id, representative));
        }
        return new PizzaSliceData(0, normalized, legacyMozzarella);
    }

    public record Topping(ResourceLocation canonicalId, ItemStack originalStack) {
        public static final Codec<Topping> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        ResourceLocation.CODEC.fieldOf("canonical").forGetter(Topping::canonicalId),
                        ItemStack.CODEC.fieldOf("original_stack").forGetter(Topping::originalStack)
                ).apply(instance, Topping::new)
        );

        public Topping {
            Objects.requireNonNull(canonicalId, "canonicalId");
            if (originalStack.isEmpty() || originalStack.getCount() != 1) {
                throw new IllegalArgumentException("Pizza slice ingredient must be one item");
            }
            originalStack = originalStack.copy();
        }

        @Override
        public ItemStack originalStack() {
            return originalStack.copy();
        }
    }

    public static PizzaSliceData fromPizza(PizzaItemData whole, int quarter) {
        List<Topping> selected = new ArrayList<>();
        for (PizzaToppingApplication application : whole.composition().applications()) {
            if (application.covers(quarter)) {
                selected.add(new Topping(application.canonicalId(), application.originalStack()));
            }
        }
        return new PizzaSliceData(quarter, selected, whole.legacyMozzarellaAt(quarter));
    }

    public static PizzaSliceData empty() {
        return new PizzaSliceData(0, List.of(), false);
    }
}
