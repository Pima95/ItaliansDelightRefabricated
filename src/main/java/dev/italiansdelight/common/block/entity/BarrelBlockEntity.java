package dev.italiansdelight.common.block.entity;

import dev.italiansdelight.common.fluid.CompatibleFluidTank;
import dev.italiansdelight.common.registry.ModBlockEntities;
import dev.italiansdelight.common.block.BarrelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** 16 buckets: registered Forge fluids retain NBT; legacy milk/whey retain IDs. */
public final class BarrelBlockEntity extends BlockEntity {
    public static final int CAPACITY = 16_000;
    public static final int BUCKET_AMOUNT = 1_000;
    public static final int BOTTLE_AMOUNT = 250;

    private final CompatibleFluidTank tank = new CompatibleFluidTank(CAPACITY, false,
        () -> !getBlockState().getValue(BarrelBlock.WATERLOGGED),
        this::changedAndSync);

    public BarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BARREL, pos, state);
    }
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.of(() -> tank);

    @Override public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) return fluidCapability.cast();
        return super.getCapability(capability, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        fluidCapability.invalidate();
    }

    @Override public void reviveCaps() {
        super.reviveCaps();
        fluidCapability = LazyOptional.of(() -> tank);
    }

    public CompatibleFluidTank getFluidStorage() { return tank; }
    public FluidStack getFluidVariant() { return tank.currentVariant(); }
    public int getAmount() { return tank.amountMb(); }
    public String getFluidId() { return tank.id(); }
    public boolean isEmpty() { return tank.isEmptyTank(); }
    public boolean insert(String id, int volume) { return tank.insertMb(id, volume); }
    public boolean extract(int volume) { return tank.extractMb(volume); }

    public void preserveContents(ItemStack stack) {
        if (tank.isEmptyTank()) return;
        CompoundTag data = new CompoundTag();
        tank.save(data);
        BlockItem.setBlockEntityData(stack, getType(), data);
    }
    private void changedAndSync() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = level.getBlockState(worldPosition);
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }
    @Override public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override protected void saveAdditional(CompoundTag output) {
        super.saveAdditional(output);
        tank.save(output);
    }
    @Override public void load(CompoundTag input) {
        super.load(input);
        tank.load(input, true);
    }
}
