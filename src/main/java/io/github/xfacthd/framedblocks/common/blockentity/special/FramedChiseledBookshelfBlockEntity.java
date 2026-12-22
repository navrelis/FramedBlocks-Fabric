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
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FramedChiseledBookshelfBlockEntity extends ChiseledBookShelfBlockEntity implements DelegatingFramedBlockEntity, BlockEntitySyncExtension
{
    public static final String INVENTORY_NBT_KEY = ContainerHelper.TAG_ITEMS;
    public static final String LAST_SLOT_NBT_KEY = "last_interacted_slot";

    private final WrappedFramedBlockEntity delegate;

    public FramedChiseledBookshelfBlockEntity(BlockPos pos, BlockState state)
    {
        super(pos, state);
        this.delegate = new WrappedFramedBlockEntity(this);
    }

    @Override
    public WrappedFramedBlockEntity unwrap()
    {
        return delegate;
    }

    @Override
    public BlockEntityType<?> getType()
    {
        return FBContent.BE_TYPE_FRAMED_CHISELED_BOOKSHELF.value();
    }

    /**
     * Vanilla validates the block state against the type passed to the super constructor (NeoForge validates against
     * {@link #getType()}), which would reject the framed block
     */
    @Override
    public boolean isValidBlockState(BlockState state)
    {
        return getType().isValid(state);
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
<<<<<<< HEAD
    public void onDataPacket(Connection net, CompoundTag nbt, HolderLookup.Provider provider)
    {
        delegate.onDataPacket(net, nbt, provider, super::loadWithComponents);
=======
    public Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return delegate.getUpdatePacket();
    }

    @Override
    public void onDataPacket(Connection net, ValueInput input)
    {
        delegate.onDataPacket(net, input);
>>>>>>> claude/nifty-bhabha-4d9d27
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
}
