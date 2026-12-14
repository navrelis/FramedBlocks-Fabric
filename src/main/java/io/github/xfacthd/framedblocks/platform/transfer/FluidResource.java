package io.github.xfacthd.framedblocks.platform.transfer;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Objects;

/**
 * Stand-in for NeoForge's {@code FluidResource}: a {@link Fluid} with a {@link DataComponentPatch}, without an amount.
 * Fabric counterpart: {@code FluidVariant}
 * <p>
 * Owner: N-C3
 */
public final class FluidResource implements Resource
{
    public static final FluidResource EMPTY = new FluidResource(Fluids.EMPTY, DataComponentPatch.EMPTY);
    public static final Codec<FluidResource> CODEC = BuiltInRegistries.FLUID.byNameCodec().xmap(FluidResource::of, FluidResource::getFluid);

    private final Fluid fluid;
    private final DataComponentPatch patch;
    private final int hash;

    private FluidResource(Fluid fluid, DataComponentPatch patch)
    {
        this.fluid = fluid;
        this.patch = patch;
        this.hash = Objects.hash(fluid, patch);
    }

    public static FluidResource of(Fluid fluid)
    {
        return of(fluid, DataComponentPatch.EMPTY);
    }

    public static FluidResource of(Fluid fluid, DataComponentPatch patch)
    {
        return fluid == Fluids.EMPTY ? EMPTY : new FluidResource(fluid, patch);
    }

    /**
     * {@return the resource equivalent to the given Fabric variant}
     */
    public static FluidResource of(FluidVariant variant)
    {
        return variant.isBlank() ? EMPTY : new FluidResource(variant.getFluid(), variant.getComponentsPatch());
    }

    public static FluidResource of(FluidStack stack)
    {
        return of(stack.getFluid(), stack.getComponentsPatch());
    }

    @Override
    public boolean isEmpty()
    {
        return fluid == Fluids.EMPTY;
    }

    public Fluid getFluid()
    {
        return fluid;
    }

    public DataComponentPatch getComponentsPatch()
    {
        return patch;
    }

    public boolean isComponentsPatchEmpty()
    {
        return patch.isEmpty();
    }

    public boolean is(Fluid fluid)
    {
        return this.fluid == fluid;
    }

    public boolean matches(FluidStack stack)
    {
        return stack.getFluid() == fluid && patch.equals(stack.getComponentsPatch());
    }

    /**
     * {@return the Fabric variant equivalent to this resource}
     */
    public FluidVariant toVariant()
    {
        return isEmpty() ? FluidVariant.blank() : FluidVariant.of(fluid, patch);
    }

    public FluidStack toStack(int amount)
    {
        return new FluidStack(fluid, amount, patch);
    }

    @Override
    public boolean equals(Object obj)
    {
        return obj == this || (obj instanceof FluidResource other && fluid == other.fluid && patch.equals(other.patch));
    }

    @Override
    public int hashCode()
    {
        return hash;
    }

    @Override
    public String toString()
    {
        return "FluidResource{" + BuiltInRegistries.FLUID.getKey(fluid) + ", " + patch + "}";
    }
}
