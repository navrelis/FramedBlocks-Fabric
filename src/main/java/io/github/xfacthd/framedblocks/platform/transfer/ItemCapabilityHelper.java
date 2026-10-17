package io.github.xfacthd.framedblocks.platform.transfer;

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
     * Replacement for NeoForge's {@code ItemStack#getCapability(ItemCapability, Object)}
     */
    @Nullable
    public static <T, C> T getCapability(ItemStack stack, ItemCapability<T, C> capability, C context)
    {
        // TODO N-C3: query the Fabric item storage lookup
        return null;
    }

    /**
     * Replacement for NeoForge's {@code ItemStack#getCapability(ItemCapability)}
     */
    @Nullable
    public static <T> T getCapability(ItemStack stack, ItemCapability<T, Void> capability)
    {
        // TODO N-C3: query a Fabric ItemApiLookup for the capability
        return null;
    }

    /**
     * Replacement for NeoForge's {@code BlockEntity#invalidateCapabilities()}
     */
    public static void invalidateCapabilities(BlockEntity blockEntity)
    {
        // TODO N-C3: Fabric lookups are not cached, nothing to invalidate unless a cache is added
    }

    private ItemCapabilityHelper() { }
}
