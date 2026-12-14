package xfacthd.framedblocks.common.util;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import xfacthd.framedblocks.api.util.Utils;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.common.data.BlockType;
import xfacthd.framedblocks.common.data.FramedToolType;

public final class FramedCreativeTab
{
    public static CreativeModeTab makeTab()
    {
        // Forge's withTabsBefore(SPAWN_EGGS) has no counterpart, modded tabs are placed after the vanilla tabs
        return FabricItemGroup.builder(Utils.rl("framed_blocks"))
                .title(Component.translatable("itemGroup.framed_blocks"))
                .icon(() -> new ItemStack(FBContent.BLOCK_FRAMED_CUBE.get()))
                .displayItems((features, output, hasPermissions) ->
                {
                    for (BlockType type : BlockType.values())
                    {
                        // Simple workaround for these two needing dedicated items for blueprint purposes
                        if (type == BlockType.FRAMED_DOUBLE_SLAB || type == BlockType.FRAMED_DOUBLE_PANEL)
                        {
                            continue;
                        }

                        if (type.hasBlockItem())
                        {
                            output.accept(FBContent.byType(type));
                        }
                    }

                    output.accept(FBContent.BLOCK_FRAMING_SAW.get());
                    output.accept(FBContent.BLOCK_POWERED_FRAMING_SAW.get());

                    for (FramedToolType tool : FramedToolType.values())
                    {
                        output.accept(FBContent.toolByType(tool));
                    }

                    output.accept(FBContent.ITEM_FRAMED_REINFORCEMENT.get());
                })
                .build();
    }

    private FramedCreativeTab() { }
}
