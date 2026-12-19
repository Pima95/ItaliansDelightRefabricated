package dev.italiansdelight.common.fluid;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import dev.italiansdelight.common.registry.ModRegistries;
import dev.italiansdelight.common.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FlowingFluid;

/** Water-like in-world movement (via minecraft:water fluid tag), but NEVER creates new sources. */
public final class AppleJuiceFluid extends FlowingFluid {
    public AppleJuiceFluid() {
        super(Fluid.Properties.of()
            .bucketItem(ResourceKey.create(Registries.ITEM, ModRegistries.id("apple_juice_bucket")))
            .soundEvent(SoundEvents.BUCKET_FILL).explosionResistance(100.0F));
    }
    @Override protected BlockState createLegacyBlock(FluidState state) {
        return ModBlocks.APPLE_JUICE_FLUID_BLOCK.defaultBlockState()
            .setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }
    // Do not consult waterSourceConversion: unlike vanilla water, two sources never generate a third.
    @Override protected boolean canConvertToSource(ServerLevel world) { return false; }
    @Override protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState state) {
        Block.dropResources(state, world, pos, world.getBlockEntity(pos));
    }
    @Override protected int getSlopeFindDistance(LevelReader world) { return 4; }
    @Override public int getDropOff(LevelReader world) { return 1; }
    @Override public int getTickDelay(LevelReader world) { return 5; }
    @Override public boolean canBeReplacedWith(FluidState state, BlockGetter world, BlockPos pos,
                                                FluidState other, Direction direction) {
        return direction == Direction.DOWN && other.getType() != this;
    }
}
