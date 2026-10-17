package io.github.xfacthd.framedblocks.platform.transfer;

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
     * Replacement for {@code Fluid#getFluidType()#getDescription()}
     */
    public static MutableComponent getDescription(Fluid fluid)
    {
        return Component.translatable(Util.makeDescriptionId("fluid", BuiltInRegistries.FLUID.getKey(fluid)));
    }

    private FluidType() { }
}
