package io.github.xfacthd.framedblocks.api.block.item;

import com.google.common.base.Preconditions;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class FramedBlockItem extends BlockItem implements IFramedBlockItem
{
    private final boolean customEmptyPlaceSound;

    public FramedBlockItem(Block block, Properties props)
    {
        this(block, props, false);
    }

    public FramedBlockItem(Block block, Properties props, boolean customEmptyPlaceSound)
    {
        super(block, props);
        this.customEmptyPlaceSound = customEmptyPlaceSound;
        Preconditions.checkArgument(block instanceof IFramedBlock);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context)
    {
        return handlePlace(context, super::place);
    }

    @Override
    public boolean useCustomEmptyPlaceSound()
    {
        return customEmptyPlaceSound;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> appender, TooltipFlag flag)
    {
        IFramedBlockItem.appendCamoHoverText(stack, appender);
    }
}
