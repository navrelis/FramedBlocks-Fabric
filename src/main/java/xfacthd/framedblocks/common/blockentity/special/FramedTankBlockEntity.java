package xfacthd.framedblocks.common.blockentity.special;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.FluidStorageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import xfacthd.framedblocks.api.block.FramedBlockEntity;
import xfacthd.framedblocks.api.block.FramedProperties;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.common.capability.TankFluidHandler;
import xfacthd.framedblocks.platform.transfer.FluidHandlerStorage;
import xfacthd.framedblocks.platform.transfer.FluidStack;
import xfacthd.framedblocks.platform.transfer.IFluidHandler;

public class FramedTankBlockEntity extends FramedBlockEntity
{
    private final TankFluidHandler fluidHandler = new TankFluidHandler(this);
    private final FluidHandlerStorage fluidStorage = new FluidHandlerStorage(fluidHandler, () -> !isRemoved());

    public FramedTankBlockEntity(BlockPos pos, BlockState state)
    {
        super(FBContent.BE_TYPE_FRAMED_TANK.get(), pos, state);
    }

    public InteractionResult handleTankInteraction(Player player, InteractionHand hand)
    {
        if (FluidStorageUtil.interactWithFluidStorage(fluidStorage, player, hand))
        {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    public FluidStack getContents()
    {
        return fluidHandler.getFluid();
    }

    public IFluidHandler getFluidHandler()
    {
        return fluidHandler;
    }

    public Storage<FluidVariant> getFluidStorage()
    {
        return fluidStorage;
    }

    public void onTankContentsChanged()
    {
        if (level == null || level.isClientSide()) return;

        setChanged();
        if (!getBlockState().getValue(FramedProperties.SOLID))
        {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public int getAnalogSignal()
    {
        return fluidHandler.getFluid().getAmount() * 15 / TankFluidHandler.CAPACITY;
    }

    @Override
    public CompoundTag getUpdateTag()
    {
        CompoundTag tag = super.getUpdateTag();
        fluidHandler.save(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag nbt)
    {
        super.handleUpdateTag(nbt);
        fluidHandler.load(nbt);
    }

    @Override
    protected void writeToDataPacket(CompoundTag nbt)
    {
        super.writeToDataPacket(nbt);
        fluidHandler.save(nbt);
    }

    @Override
    protected boolean readFromDataPacket(CompoundTag nbt)
    {
        fluidHandler.load(nbt);
        return super.readFromDataPacket(nbt);
    }

    @Override
    public void load(CompoundTag nbt)
    {
        super.load(nbt);
        fluidHandler.load(nbt);
    }

    @Override
    public void saveAdditional(CompoundTag nbt)
    {
        super.saveAdditional(nbt);
        fluidHandler.save(nbt);
    }
}
