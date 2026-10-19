package io.github.xfacthd.framedblocks.common.item.block;

import io.github.xfacthd.framedblocks.api.block.item.IFramedBlockItem;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class FramedStandingAndWallBlockItem extends StandingAndWallBlockItem implements IFramedBlockItem
{
    public FramedStandingAndWallBlockItem(Block block, Block wallBlock, Direction attachDir, Properties properties)
    {
        super(block, wallBlock, attachDir, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context)
    {
        return handlePlace(context, super::place);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> appender, TooltipFlag flag)
    {
        IFramedBlockItem.appendCamoHoverText(stack, appender);
    }
}
