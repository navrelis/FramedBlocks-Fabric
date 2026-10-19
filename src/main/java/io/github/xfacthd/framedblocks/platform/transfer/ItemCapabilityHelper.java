package io.github.xfacthd.framedblocks.platform.transfer;

import io.github.xfacthd.framedblocks.platform.transfer.RegisterCapabilitiesEvent.ItemCapabilityProvider;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

/**
 * Replacements for the capability query methods which NeoForge added to {@link ItemStack} and {@link BlockEntity}
 * <p>
 * Owner: N-C3
 */
public final class ItemCapabilityHelper
{
    /**
     * Replacement for NeoForge's {@code ItemStack#getCapability(ItemCapability, Object)}. The fluid item capability
     * ({@link Capabilities.Fluid#ITEM}) is answered by the providers registered through
     * {@link RegisterCapabilitiesEvent} first and by Fabric's {@code FluidStorage.ITEM} (buckets, bottles, items of other
     * mods) second, wrapped in a {@link FabricFluidStorageHandler}. All other capabilities are looked up in an
     * {@link ItemApiLookup} with the id and types of the capability
     */
    @Nullable
    @SuppressWarnings("unchecked")
    public static <T, C> T getCapability(ItemStack stack, ItemCapability<T, C> capability, C context)
    {
        if (stack.isEmpty())
        {
            return null;
        }
        if (capability == Capabilities.Fluid.ITEM)
        {
            return (T) getFluidHandler(stack, (ItemAccess) context);
        }
        return getLookup(capability).find(stack, context);
    }

    /**
     * Replacement for NeoForge's {@code ItemStack#getCapability(ItemCapability)}
     */
    @Nullable
    public static <T> T getCapability(ItemStack stack, ItemCapability<T, Void> capability)
    {
        if (stack.isEmpty())
        {
            return null;
        }
        return getLookup(capability).find(stack, null);
    }

    /**
     * Replacement for NeoForge's {@code BlockEntity#invalidateCapabilities()}. A no-op: Fabric's block lookups call the
     * registered providers on every query ({@code BlockApiCache} only caches the provider and the block entity, which
     * it invalidates itself on block state and block entity changes), so there are no cached handlers to invalidate
     */
    public static void invalidateCapabilities(BlockEntity blockEntity)
    {
        // Nothing to invalidate, see above
    }

    @Nullable
    private static ResourceHandler<FluidResource> getFluidHandler(ItemStack stack, ItemAccess access)
    {
        ItemCapabilityProvider<ResourceHandler<FluidResource>, ItemAccess> provider = TransferSetup.getFluidItemProvider(stack.getItem());
        if (provider != null)
        {
            return provider.getCapability(stack, access);
        }
        Storage<FluidVariant> storage = FluidStorage.ITEM.find(stack, ItemAccessContext.of(access));
        return storage != null ? new FabricFluidStorageHandler(storage) : null;
    }

    private static <T, C> ItemApiLookup<T, C> getLookup(ItemCapability<T, C> capability)
    {
        return ItemApiLookup.get(capability.id(), capability.type(), capability.contextType());
    }

    private ItemCapabilityHelper() { }
}
