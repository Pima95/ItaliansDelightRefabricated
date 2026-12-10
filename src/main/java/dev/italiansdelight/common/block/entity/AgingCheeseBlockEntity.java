package dev.italiansdelight.common.block.entity;


import net.minecraft.nbt.CompoundTag;

import java.util.Optional;

import dev.italiansdelight.common.aging.AgingCheeseType;
import dev.italiansdelight.common.block.AgingCheeseBlock;
import dev.italiansdelight.common.crafting.CheeseAgingRecipe;
import dev.italiansdelight.common.registry.ModBlockEntities;
import dev.italiansdelight.common.registry.ModRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * World-side aging progress for one cheese wheel placed on a flat surface.
 *
 * Only elapsed ticks are persisted. Progress never moves back into an
 * ItemStack, so removing/breaking an incomplete cheese resets it by design.
 */
public final class AgingCheeseBlockEntity
    extends BlockEntity {

    private int elapsedTicks;

    private final RecipeManager.CachedCheck<
        Container,
        CheeseAgingRecipe
    > quickCheck;

    public AgingCheeseBlockEntity(
        BlockPos pos,
        BlockState state
    ) {
        super(
            ModBlockEntities.AGING_CHEESE,
            pos,
            state
        );

        this.quickCheck =
            RecipeManager.createCheck(
                ModRecipes.CHEESE_AGING_TYPE
            );
    }

    public static void serverTick(
        ServerLevel level,
        BlockPos pos,
        BlockState state,
        AgingCheeseBlockEntity blockEntity
    ) {
        // Recheck loaded/mature wheels as well as progressing ones: a block
        // saved without its supporting floor can otherwise survive forever
        // without receiving any new neighbor update.
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
            return;
        }

        if (
            state.getValue(
                AgingCheeseBlock.MATURE
            )
        ) {
            return;
        }

        AgingCheeseType cheeseType =
            state.getValue(
                AgingCheeseBlock.CHEESE
            );

        if (!cheeseType.agesOnSurface()) {
            return;
        }

        Optional<CheeseAgingRecipe>
            recipeHolder =
                blockEntity.quickCheck
                    .getRecipeFor(
                        new SimpleContainer(
                            cheeseType.freshStack()
                        ),
                        level
                    );

        if (recipeHolder.isEmpty()) {
            return;
        }

        CheeseAgingRecipe recipe =
            recipeHolder.get()
                ;

        blockEntity.elapsedTicks++;

        if (
            blockEntity.elapsedTicks
                >= recipe.getAgingTime()
        ) {
            blockEntity.elapsedTicks =
                recipe.getAgingTime();

            level.setBlock(
                pos,
                state.setValue(
                    AgingCheeseBlock.MATURE,
                    true
                ),
                Block.UPDATE_CLIENTS
            );
        }

        blockEntity.setChanged();
    }

    /**
     * Returns exactly what the player receives when the placed cheese leaves
     * the world. Incomplete wheels always return their clean fresh ItemStack.
     */
    public ItemStack getPickupStack(
        ServerLevel level,
        BlockState state
    ) {
        AgingCheeseType cheeseType =
            state.getValue(
                AgingCheeseBlock.CHEESE
            );

        if (
            !state.getValue(
                AgingCheeseBlock.MATURE
            )
        ) {
            return cheeseType.freshStack();
        }

        // A finished cheese placed by the player must remain that exact item,
        // even if a datapack changes the aging recipe output afterwards.
        if (elapsedTicks == 0 || !cheeseType.agesOnSurface()) {
            return cheeseType.matureStack();
        }

        Optional<CheeseAgingRecipe>
            recipeHolder =
                quickCheck.getRecipeFor(
                    new SimpleContainer(
                        cheeseType.freshStack()
                    ),
                    level
                );

        return recipeHolder
            .map(holder ->
                holder
                    .getResultTemplate()
                    .copy()
            )
            .orElseGet(
                cheeseType::matureStack
            );
    }

    public int getElapsedTicks() {
        return elapsedTicks;
    }

    @Override
    public void load(
        CompoundTag input
    ) {
        super.load(input);

        elapsedTicks =
            Math.max(
                0,
                (input.contains("ElapsedTicks", net.minecraft.nbt.Tag.TAG_ANY_NUMERIC) ? input.getInt("ElapsedTicks") : 0)
            );
    }

    @Override
    protected void saveAdditional(
        CompoundTag output
    ) {
        output.putInt(
            "ElapsedTicks",
            elapsedTicks
        );

        super.saveAdditional(output);
    }
}
