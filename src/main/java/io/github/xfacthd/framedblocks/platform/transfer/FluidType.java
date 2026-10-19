package io.github.xfacthd.framedblocks.platform.transfer;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.util.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.material.Fluid;

/**
 * Stand-in for the parts of NeoForge's {@code FluidType} used by FramedBlocks. Fluid amounts are given in millibuckets
 * <p>
 * Owner: N-C3
 */
public final class FluidType
{
    public static final int BUCKET_VOLUME = 1000;
    /**
     * Droplets (the unit of the Fabric Transfer API, {@link FluidConstants#BUCKET} per bucket) per millibucket
     */
    public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / BUCKET_VOLUME;

    /**
     * {@return the amount of whole millibuckets in the given amount of droplets, rounded down}
     */
    public static int toMillibuckets(long droplets)
    {
        return (int) Math.min(droplets / DROPLETS_PER_MB, Integer.MAX_VALUE);
    }

    public static long toDroplets(int millibuckets)
    {
        return millibuckets * DROPLETS_PER_MB;
    }

    /**
     * Replacement for {@code Fluid#getFluidType()#getDescription()}
     */
    public static MutableComponent getDescription(Fluid fluid)
    {
        return Component.translatable(Util.makeDescriptionId("fluid", BuiltInRegistries.FLUID.getKey(fluid)));
    }

    private FluidType() { }
}
