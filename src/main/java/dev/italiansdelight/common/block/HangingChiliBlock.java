package dev.italiansdelight.common.block;

import dev.italiansdelight.common.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import vectorwing.farmersdelight.common.block.HangingTomatoBlock;

/**
 * FDR HangingTomatoBlock equivalent. No duplicate rope: a chili replaces
 * one real FDR rope while growing, then optionally restores the same rope
 * when broken, without relying on removed FDR internals.
 */
public final class HangingChiliBlock extends ChiliCropBlock {
    public HangingChiliBlock(Properties properties) {
        super(properties, true);
        registerDefaultState(stateDefinition.any().setValue(CHILI_AGE, 0));
    }


    // Reuse FDR TomatoBlock#getShape for hanging peppers as well.

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        // Like HangingTomatoBlock: age ONLY. No ghost root/stake flags.
        builder.add(CHILI_AGE);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return (below.is(ModBlocks.CHILI_CROP) || below.is(ModBlocks.CHILI_ON_ROPE))
            && hasGoodCropConditions(level, pos);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // FDR HangingTomatoBlock does not read ROPELOGGED (not a property of
        // hanging blocks). Its version would throw on an unsupported state.
        if (!state.canSurvive(level, pos) && level.destroyBlock(pos, true)
                && level.getBlockState(pos).isAir()) {
            HangingTomatoBlock.placeRope(level, pos);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel serverLevel) {
            // Restore only after vanilla destruction and loot processing.
            serverLevel.getServer().execute(() -> {
                if (serverLevel.getBlockState(pos).isAir()) {
                    HangingTomatoBlock.placeRope(serverLevel, pos);
                }
            });
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
