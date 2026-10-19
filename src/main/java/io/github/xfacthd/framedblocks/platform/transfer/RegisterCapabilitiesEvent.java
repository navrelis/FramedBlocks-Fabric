package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Stand-in for NeoForge's {@code RegisterCapabilitiesEvent}, dispatched through
 * {@link io.github.xfacthd.framedblocks.platform.event.ModEvents} by {@link TransferSetup}. The registrations are
 * collected here and bound to Fabric's {@code ItemStorage.SIDED}, {@code FluidStorage.SIDED},
 * {@code FluidStorage.ITEM} and (Team Reborn Energy) {@code EnergyStorage.SIDED} lookups by {@link TransferSetup}
 * <p>
 * Owner: N-C3
 */
public final class RegisterCapabilitiesEvent
{
    private final List<BlockEntityRegistration<?, ?, ?>> blockEntityRegistrations = new ArrayList<>();
    private final List<ItemRegistration<?, ?>> itemRegistrations = new ArrayList<>();

    public <T, C, BE extends BlockEntity> void registerBlockEntity(
            BlockCapability<T, C> capability, BlockEntityType<BE> type, BlockEntityCapabilityProvider<? super BE, C, T> provider
    )
    {
        blockEntityRegistrations.add(new BlockEntityRegistration<>(capability, type, provider));
    }

    public <T, C> void registerItem(ItemCapability<T, C> capability, ItemCapabilityProvider<T, C> provider, ItemLike... items)
    {
        itemRegistrations.add(new ItemRegistration<>(capability, provider, items));
    }

    public List<BlockEntityRegistration<?, ?, ?>> getBlockEntityRegistrations()
    {
        return blockEntityRegistrations;
    }

    public List<ItemRegistration<?, ?>> getItemRegistrations()
    {
        return itemRegistrations;
    }

    @FunctionalInterface
    public interface BlockEntityCapabilityProvider<BE extends BlockEntity, C, T>
    {
        @Nullable
        T getCapability(BE blockEntity, C context);
    }

    @FunctionalInterface
    public interface ItemCapabilityProvider<T, C>
    {
        @Nullable
        T getCapability(ItemStack stack, C context);
    }

    public record BlockEntityRegistration<T, C, BE extends BlockEntity>(
            BlockCapability<T, C> capability, BlockEntityType<BE> type, BlockEntityCapabilityProvider<? super BE, C, T> provider
    ) { }

    public record ItemRegistration<T, C>(ItemCapability<T, C> capability, ItemCapabilityProvider<T, C> provider, ItemLike[] items) { }
}
