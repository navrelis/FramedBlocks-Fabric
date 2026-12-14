package io.github.xfacthd.framedblocks.common.blockentity.special;

import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.capability.fluid.TankFluidResourceHandler;
import io.github.xfacthd.framedblocks.platform.transfer.FluidResource;
import io.github.xfacthd.framedblocks.platform.transfer.FluidStack;
import io.github.xfacthd.framedblocks.platform.transfer.FluidUtil;
import io.github.xfacthd.framedblocks.platform.transfer.ResourceHandler;
import io.github.xfacthd.framedblocks.platform.transfer.ResourceHandlerUtil;
import io.github.xfacthd.framedblocks.platform.transfer.SimpleFluidContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class FramedTankBlockEntity extends FramedBlockEntity
{
    private final TankFluidResourceHandler fluidHandler = new TankFluidResourceHandler(this);

    public FramedTankBlockEntity(BlockPos pos, BlockState state)
    {
        super(FBContent.BE_TYPE_FRAMED_TANK.value(), pos, state);
    }

    public InteractionResult handleTankInteraction(Player player, InteractionHand hand)
    {
        if (FluidUtil.interactWithFluidHandler(player, hand, worldPosition, fluidHandler))
        {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    public FluidStack getContents()
    {
        return fluidHandler.getResource(0).toStack(fluidHandler.getAmountAsInt(0));
    }

    public ResourceHandler<FluidResource> getFluidHandler()
    {
        return fluidHandler;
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
        return ResourceHandlerUtil.getRedstoneSignalFromResourceHandler(fluidHandler);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider)
    {
        CompoundTag tag = super.getUpdateTag(provider);
        fluidHandler.save(tag, provider);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.handleUpdateTag(nbt, provider);
        fluidHandler.load(nbt, provider);
    }

    @Override
    protected void writeToDataPacket(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.writeToDataPacket(nbt, provider);
        fluidHandler.save(nbt, provider);
    }

    @Override
    protected boolean readFromDataPacket(CompoundTag nbt, HolderLookup.Provider provider)
    {
        fluidHandler.load(nbt, provider);
        return super.readFromDataPacket(nbt, provider);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag)
    {
        super.removeComponentsFromTag(tag);
        tag.remove(TankFluidResourceHandler.FLUID_NBT_KEY);
    }

    @Override
    protected void applyMiscComponents(DataComponentGetter input)
    {
        SimpleFluidContent content = input.getOrDefault(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.EMPTY);
        if (!content.isEmpty())
        {
            fluidHandler.setContent(content);
        }
    }

    @Override
    protected void collectMiscComponents(DataComponentMap.Builder builder)
    {
        FluidResource contents = fluidHandler.getResource(0);
        if (!contents.isEmpty())
        {
            int amount = fluidHandler.getAmountAsInt(0);
            builder.set(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.copyOf(contents.toStack(amount)));
        }
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.loadAdditional(nbt, provider);
        fluidHandler.load(nbt, provider);
    }

    @Override
    public void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.saveAdditional(nbt, provider);
        fluidHandler.save(nbt, provider);
    }
}
