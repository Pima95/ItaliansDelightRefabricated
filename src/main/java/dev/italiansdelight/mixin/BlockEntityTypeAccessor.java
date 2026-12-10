package dev.italiansdelight.mixin;

import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Extend the vanilla/FD valid block sets without discarding existing entries. */
@Mixin(BlockEntityType.class)
public interface BlockEntityTypeAccessor {
    @Accessor("validBlocks")
    Set<Block> italiansdelight$getValidBlocks();

    @Mutable
    @Accessor("validBlocks")
    void italiansdelight$setValidBlocks(Set<Block> blocks);
}
