package xfacthd.framedblocks.common.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import xfacthd.framedblocks.common.blockentity.special.FramedTankBlockEntity;
import xfacthd.framedblocks.platform.transfer.FluidStack;
import xfacthd.framedblocks.platform.transfer.FluidUnits;
import xfacthd.framedblocks.platform.transfer.IFluidHandlerModifiable;

public final class TankFluidHandler implements IFluidHandlerModifiable
{
    public static final int CAPACITY = 16 * FluidUnits.BUCKET_VOLUME;
    public static final String FLUID_NBT_KEY = "fluid";
    public static final String BLOCK_ENTITY_TAG_KEY = "BlockEntityTag";

    private final FramedTankBlockEntity blockEntity;
    private FluidStack fluid = FluidStack.EMPTY;
    private int silentDepth = 0;

    public TankFluidHandler(FramedTankBlockEntity blockEntity)
    {
        this.blockEntity = blockEntity;
    }

    @Override
    public int getTanks()
    {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank)
    {
        return tank == 0 ? fluid : FluidStack.EMPTY;
    }

    @Override
    public void setFluidInTank(int tank, FluidStack stack)
    {
        if (tank == 0)
        {
            setFluid(stack);
        }
    }

    @Override
    public int getTankCapacity(int tank)
    {
        return tank == 0 ? CAPACITY : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack)
    {
        return tank == 0;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action)
    {
        if (!resource.isEmpty() && (fluid.isEmpty() || FluidStack.isSameFluidSameTag(resource, fluid)))
        {
            int toFill = Math.min(CAPACITY - fluid.getAmount(), resource.getAmount());
            if (toFill > 0)
            {
                if (action.execute())
                {
                    if (fluid.isEmpty())
                    {
                        fluid = resource.copyWithAmount(toFill);
                    }
                    else
                    {
                        fluid.grow(toFill);
                    }
                    onContentsChanged();
                }
                return toFill;
            }
        }
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action)
    {
        if (!resource.isEmpty() && FluidStack.isSameFluidSameTag(resource, fluid))
        {
            return drain(resource.getAmount(), action);
        }
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action)
    {
        if (maxDrain > 0 && !fluid.isEmpty())
        {
            int toDrain = Math.min(maxDrain, fluid.getAmount());
            FluidStack drained = fluid.copyWithAmount(toDrain);
            if (action.execute())
            {
                if (toDrain == fluid.getAmount())
                {
                    fluid = FluidStack.EMPTY;
                }
                else
                {
                    fluid.shrink(toDrain);
                }
                onContentsChanged();
            }
            return drained;
        }
        return FluidStack.EMPTY;
    }

    public void setFluid(FluidStack fluid)
    {
        this.fluid = fluid;
        onContentsChanged();
    }

    public FluidStack getFluid()
    {
        return fluid;
    }

    @Override
    public void beginSilentChanges()
    {
        silentDepth++;
    }

    @Override
    public void endSilentChanges()
    {
        silentDepth--;
    }

    @Override
    public void notifyContentsChanged()
    {
        blockEntity.onTankContentsChanged();
    }

    private void onContentsChanged()
    {
        if (silentDepth == 0)
        {
            blockEntity.onTankContentsChanged();
        }
    }

    public static FluidStack readFromItem(ItemStack stack)
    {
        CompoundTag tag = stack.getTagElement(BLOCK_ENTITY_TAG_KEY);
        return tag != null ? FluidStack.parseOptional(tag.getCompound(FLUID_NBT_KEY)) : FluidStack.EMPTY;
    }

    public static void writeToItem(ItemStack stack, FluidStack fluid)
    {
        CompoundTag tag = stack.getTagElement(BLOCK_ENTITY_TAG_KEY);
        if (fluid.isEmpty())
        {
            if (tag != null)
            {
                tag.remove(FLUID_NBT_KEY);
                if (tag.isEmpty())
                {
                    stack.removeTagKey(BLOCK_ENTITY_TAG_KEY);
                }
            }
        }
        else
        {
            stack.getOrCreateTagElement(BLOCK_ENTITY_TAG_KEY).put(FLUID_NBT_KEY, fluid.save());
        }
    }

    public void load(CompoundTag tag)
    {
        fluid = FluidStack.parseOptional(tag.getCompound(FLUID_NBT_KEY));
    }

    public void save(CompoundTag nbt)
    {
        if (!fluid.isEmpty())
        {
            nbt.put(FLUID_NBT_KEY, fluid.save());
        }
    }
}
