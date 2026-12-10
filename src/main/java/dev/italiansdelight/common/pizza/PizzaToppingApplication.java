package dev.italiansdelight.common.pizza;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * One ingredient consumed once and painted over one or more physical quarters.
 * Kept in chronological order by {@link PizzaComposition}.
 *
 * <p>Original and remaining masks use four bits (1-15). Partial removal may
 * change the remaining mask, but must NOT return the original stack until the
 * whole application has been removed, exactly once.
 */
public record PizzaToppingApplication(
        long sequence,
        ResourceLocation canonicalId,
        ItemStack originalStack,
        int originalMask,
        int remainingMask,
        boolean bowlReturnedOnCrafting
) {
    public static final Codec<PizzaToppingApplication> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.LONG.fieldOf("sequence").forGetter(PizzaToppingApplication::sequence),
                    ResourceLocation.CODEC.fieldOf("canonical").forGetter(PizzaToppingApplication::canonicalId),
                    ItemStack.CODEC.fieldOf("original_stack").forGetter(PizzaToppingApplication::originalStack),
                    Codec.INT.fieldOf("original_mask").forGetter(PizzaToppingApplication::originalMask),
                    Codec.INT.fieldOf("remaining_mask").forGetter(PizzaToppingApplication::remainingMask),
                    Codec.BOOL.optionalFieldOf("bowl_returned_on_crafting", false)
                            .forGetter(PizzaToppingApplication::bowlReturnedOnCrafting)
            ).apply(instance, PizzaToppingApplication::new)
    );

    /** Source-compatible constructor for all pre-existing saved/placed toppings. */
    public PizzaToppingApplication(
            long sequence, ResourceLocation canonicalId, ItemStack originalStack,
            int originalMask, int remainingMask
    ) {
        this(sequence, canonicalId, originalStack, originalMask, remainingMask, false);
    }

    public PizzaToppingApplication {
        Objects.requireNonNull(canonicalId, "canonicalId");
        Objects.requireNonNull(originalStack, "originalStack");
        if (sequence <= 0) {
            throw new IllegalArgumentException("Pizza topping sequence must be positive");
        }
        if (originalStack.isEmpty() || originalStack.getCount() != 1) {
            throw new IllegalArgumentException("Exactly one original item per topping application");
        }
        if (originalMask < 1 || originalMask > 15 || remainingMask < 1
                || (remainingMask & ~originalMask) != 0) {
            throw new IllegalArgumentException("Invalid pizza quarter coverage masks");
        }
        // Keep the source stack's full component data, but never leak a mutable
        // reference to the stack owned by the saved pizza.
        originalStack = originalStack.copy();
    }

    @Override
    public ItemStack originalStack() {
        return originalStack.copy();
    }

    // ItemStack does not implement value equality in Minecraft 1.21.1.
    // Components must compare identically after decoding or defensive copies.
    @Override
    public boolean equals(Object object) {
        return this == object || (object instanceof PizzaToppingApplication other
            && sequence == other.sequence
            && canonicalId.equals(other.canonicalId)
            && originalMask == other.originalMask
            && remainingMask == other.remainingMask
            && bowlReturnedOnCrafting == other.bowlReturnedOnCrafting
            && ItemStack.matches(originalStack, other.originalStack));
    }

    @Override
    public int hashCode() {
        return Objects.hash(sequence, canonicalId, originalMask, remainingMask,
            bowlReturnedOnCrafting, dev.italiansdelight.common.registry.ModDataComponents.stackHash(originalStack));
    }

    public boolean covers(int quarterIndex) {
        if (quarterIndex < 0 || quarterIndex >= 4) {
            throw new IndexOutOfBoundsException("Pizza quarter must be 0..3");
        }
        return (remainingMask & (1 << quarterIndex)) != 0;
    }

    /** A crafted sauce's empty bowl was already returned in the crafting grid. */
    public PizzaToppingApplication withCraftingBowlReturned() {
        if (!PizzaBaking.isBowlBearing(canonicalId)) {
            throw new IllegalStateException("Cannot mark a non-bowl pizza topping");
        }
        return new PizzaToppingApplication(
                sequence, canonicalId, originalStack, originalMask, remainingMask, true);
    }

    /** Preserve original coverage AND bowl refund state during partial removal. */
    public PizzaToppingApplication withRemainingMask(int mask) {
        return new PizzaToppingApplication(
                sequence, canonicalId, originalStack, originalMask, mask, bowlReturnedOnCrafting);
    }
}
