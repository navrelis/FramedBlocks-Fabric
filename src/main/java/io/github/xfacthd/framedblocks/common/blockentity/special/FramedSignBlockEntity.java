package io.github.xfacthd.framedblocks.common.blockentity.special;

import io.github.xfacthd.framedblocks.api.block.blockentity.DelegatingFramedBlockEntity;
import io.github.xfacthd.framedblocks.api.block.blockentity.WrappedFramedBlockEntity;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import io.github.xfacthd.framedblocks.platform.util.BlockEntitySyncExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public sealed class FramedSignBlockEntity extends SignBlockEntity implements DelegatingFramedBlockEntity, BlockEntitySyncExtension
{
    private final WrappedFramedBlockEntity delegate;

    public FramedSignBlockEntity(BlockPos pos, BlockState state)
    {
        this(FBContent.BE_TYPE_FRAMED_SIGN.value(), pos, state);
    }

    private FramedSignBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
        this.delegate = new WrappedFramedBlockEntity(this);
    }

    @Override
    public WrappedFramedBlockEntity unwrap()
    {
        return delegate;
    }

    @Override
    public void setRemoved()
    {
        super.setRemoved();
        delegate.setRemoved();
    }

    @Override
    public void clearRemoved()
    {
        super.clearRemoved();
        delegate.clearRemoved();
    }

    @Override
    public void setLevel(Level level)
    {
        super.setLevel(level);
        delegate.setLevel(level);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state)
    {
        super.setBlockState(state);
        delegate.setBlockState(state);
    }

    public ModelData getModelData()
    {
        return delegate.getModelData();
    }

    @Override
    public Object getRenderData()
    {
        return getModelData();
    }

    public void onLoad()
    {
        delegate.onLoadInternal();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return delegate.getUpdateTag(registries, super::getUpdateTag);
    }

    @Override
    public void handleUpdateTag(CompoundTag nbt, HolderLookup.Provider provider)
    {
        delegate.handleUpdateTag(nbt, provider, super::loadWithComponents);
    }

    @Override
    public void onDataPacket(Connection net, CompoundTag nbt, HolderLookup.Provider provider)
    {
        delegate.onDataPacket(net, nbt, provider, super::loadWithComponents);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder)
    {
        super.collectImplicitComponents(builder);
        delegate.collectImplicitComponentsForDelegate(builder);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter getter)
    {
        super.applyImplicitComponents(getter);
        delegate.applyImplicitComponentsForDelegate(getter);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag output)
    {
        super.removeComponentsFromTag(output);
        delegate.removeComponentsFromTag(output);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.loadAdditional(nbt, provider);
        delegate.loadAdditionalInternal(nbt, provider);
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.saveAdditional(nbt, provider);
        delegate.saveAdditionalInternal(nbt, provider);
    }

    public static final class Hanging extends FramedSignBlockEntity
    {
        public Hanging(BlockPos pos, BlockState state)
        {
            super(FBContent.BE_TYPE_FRAMED_HANGING_SIGN.value(), pos, state);
        }

        @Override
        public int getTextLineHeight()
        {
            return HangingSignBlockEntity.TEXT_LINE_HEIGHT;
        }

        @Override
        public int getMaxTextLineWidth()
        {
            return HangingSignBlockEntity.MAX_TEXT_LINE_WIDTH;
        }

        @Override
        public SoundEvent getSignInteractionFailedSoundEvent()
        {
            return SoundEvents.WAXED_HANGING_SIGN_INTERACT_FAIL;
        }
    }
}
