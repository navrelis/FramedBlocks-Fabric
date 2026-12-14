package io.github.xfacthd.framedblocks.common.capability.fluid;

import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedTankBlockEntity;
import io.github.xfacthd.framedblocks.platform.transfer.FluidResource;
import io.github.xfacthd.framedblocks.platform.transfer.FluidStack;
import io.github.xfacthd.framedblocks.platform.transfer.FluidStacksResourceHandler;
import io.github.xfacthd.framedblocks.platform.transfer.FluidType;
import io.github.xfacthd.framedblocks.platform.transfer.SimpleFluidContent;

public final class TankFluidResourceHandler extends FluidStacksResourceHandler
{
    public static final int CAPACITY = 16 * FluidType.BUCKET_VOLUME;
    public static final String FLUID_NBT_KEY = "fluid";

    private final FramedTankBlockEntity blockEntity;

    public TankFluidResourceHandler(FramedTankBlockEntity blockEntity)
    {
        super(1, CAPACITY);
        this.blockEntity = blockEntity;
    }

    public void setContent(SimpleFluidContent content)
    {
        set(0, FluidResource.of(content.copy()), content.getAmount());
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider)
    {
        CompoundTag tag = new CompoundTag();
        save(tag, provider);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag)
    {
        load(tag, provider);
    }

    public void save(CompoundTag tag, HolderLookup.Provider provider)
    {
        tag.store(FLUID_NBT_KEY, FluidStack.OPTIONAL_CODEC, provider.createSerializationContext(NbtOps.INSTANCE), stacks.getFirst());
    }

    public void load(CompoundTag tag, HolderLookup.Provider provider)
    {
        tag.read(FLUID_NBT_KEY, FluidStack.OPTIONAL_CODEC, provider.createSerializationContext(NbtOps.INSTANCE)).ifPresent(stack -> stacks.set(0, stack));
    }

    @Override
    protected void onContentsChanged(int index, FluidStack previousContents)
    {
        blockEntity.onTankContentsChanged();
    }
}
