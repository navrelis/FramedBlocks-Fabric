package io.github.xfacthd.framedblocks.common.compat.jade;

import io.github.xfacthd.framedblocks.common.blockentity.special.FramedItemFrameBlockEntity;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElementHelper;
import snownee.jade.api.ui.IDisplayHelper;

final class FramedItemFrameComponentProvider implements IBlockComponentProvider
{
    static final FramedItemFrameComponentProvider INSTANCE = new FramedItemFrameComponentProvider();

    private FramedItemFrameComponentProvider() { }

    @Override
    @Nullable
    public IElement getIcon(BlockAccessor accessor, IPluginConfig config, IElement currentIcon)
    {
        if (accessor.getBlockEntity() instanceof FramedItemFrameBlockEntity be && be.hasItem())
        {
            return IElementHelper.get().item(be.getItem());
        }
        return null;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor blockAccessor, IPluginConfig config)
    {
        if (blockAccessor.getBlockEntity() instanceof FramedItemFrameBlockEntity be && be.hasItem())
        {
            tooltip.add(IDisplayHelper.get().stripColor(be.getItem().getHoverName()));
        }
    }

    @Override
    public ResourceLocation getUid()
    {
        return JadeCompat.ID_ITEM_FRAME;
    }
}
