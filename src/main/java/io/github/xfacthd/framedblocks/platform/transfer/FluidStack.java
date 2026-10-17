package io.github.xfacthd.framedblocks.platform.transfer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Objects;
import java.util.Optional;

/**
 * Stand-in for NeoForge's {@code FluidStack}: a {@link Fluid} with an amount (in millibuckets) and a {@link DataComponentPatch}
 * <p>
 * Owner: N-C3
 */
public final class FluidStack
{
    public static final FluidStack EMPTY = new FluidStack(Fluids.EMPTY, 0, DataComponentPatch.EMPTY);
    public static final Codec<FluidStack> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("id").forGetter(FluidStack::getFluid),
            Codec.INT.fieldOf("amount").forGetter(FluidStack::getAmount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
    ).apply(inst, FluidStack::new));
    public static final Codec<FluidStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC).xmap(
            opt -> opt.orElse(EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.holderRegistry(Registries.FLUID),
            FluidStack::getFluidHolderForCodec,
            ByteBufCodecs.VAR_INT,
            FluidStack::getAmount,
            DataComponentPatch.STREAM_CODEC,
            FluidStack::getComponentsPatch,
            (fluid, amount, patch) -> new FluidStack(fluid.value(), amount, patch)
    );

    private final Fluid fluid;
    private int amount;
    private final DataComponentPatch patch;

    public FluidStack(Fluid fluid, int amount)
    {
        this(fluid, amount, DataComponentPatch.EMPTY);
    }

    public FluidStack(Fluid fluid, int amount, DataComponentPatch patch)
    {
        this.fluid = Objects.requireNonNull(fluid);
        this.amount = amount;
        this.patch = patch;
    }

    public boolean isEmpty()
    {
        return fluid == Fluids.EMPTY || amount <= 0;
    }

    public Fluid getFluid()
    {
        return isEmpty() ? Fluids.EMPTY : fluid;
    }

    private Holder<Fluid> getFluidHolderForCodec()
    {
        return BuiltInRegistries.FLUID.wrapAsHolder(getFluid());
    }

    public int getAmount()
    {
        return isEmpty() ? 0 : amount;
    }

    public void setAmount(int amount)
    {
        this.amount = amount;
    }

    public DataComponentPatch getComponentsPatch()
    {
        return patch;
    }

    public FluidStack copy()
    {
        return isEmpty() ? EMPTY : new FluidStack(fluid, amount, patch);
    }

    public FluidStack copyWithAmount(int amount)
    {
        return new FluidStack(fluid, amount, patch);
    }

    @Override
    public boolean equals(Object obj)
    {
        return obj == this || (obj instanceof FluidStack other && getFluid() == other.getFluid() && getAmount() == other.getAmount() && patch.equals(other.patch));
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(getFluid(), getAmount(), patch);
    }

    @Override
    public String toString()
    {
        return getAmount() + " x " + BuiltInRegistries.FLUID.getKey(getFluid());
    }
}
