package io.github.xfacthd.framedblocks.platform.transfer;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;

import java.util.Objects;

/**
 * Stand-in for NeoForge's {@code SimpleFluidContent}: an immutable fluid stack for use as a data component value
 * <p>
 * Owner: N-C3
 */
public final class SimpleFluidContent
{
    public static final SimpleFluidContent EMPTY = new SimpleFluidContent(FluidStack.EMPTY);
    public static final Codec<SimpleFluidContent> CODEC = FluidStack.OPTIONAL_CODEC.xmap(SimpleFluidContent::copyOf, SimpleFluidContent::copy);
    public static final StreamCodec<RegistryFriendlyByteBuf, SimpleFluidContent> STREAM_CODEC = FluidStack.STREAM_CODEC.map(
            SimpleFluidContent::copyOf, SimpleFluidContent::copy
    );

    private final FluidStack fluid;

    private SimpleFluidContent(FluidStack fluid)
    {
        this.fluid = fluid;
    }

    public static SimpleFluidContent copyOf(FluidStack stack)
    {
        return stack.isEmpty() ? EMPTY : new SimpleFluidContent(stack.copy());
    }

    public FluidStack copy()
    {
        return fluid.copy();
    }

    public boolean isEmpty()
    {
        return fluid.isEmpty();
    }

    public Fluid getFluid()
    {
        return fluid.getFluid();
    }

    public int getAmount()
    {
        return fluid.getAmount();
    }

    @Override
    public boolean equals(Object obj)
    {
        return obj == this || (obj instanceof SimpleFluidContent other && fluid.equals(other.fluid));
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(fluid);
    }
}
