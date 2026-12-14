package io.github.xfacthd.framedblocks.common.util;

import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.data.BlockType;
import io.github.xfacthd.framedblocks.common.data.FramedToolType;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class FramedCreativeTab
{
    /**
     * NeoForge places the tab before the spawn egg tab ({@code withTabsBefore(CreativeModeTabs.SPAWN_EGGS)}). Fabric has
     * no API to position a tab: mod tabs are appended in registration order after all vanilla tabs (only the special
     * right-aligned tabs stay last), so the position cannot be restored
     */
    public static CreativeModeTab makeTab()
    {
        return FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.framed_blocks"))
                .icon(() -> new ItemStack(FBContent.BLOCK_FRAMED_CUBE.value()))
                .displayItems((_, output) ->
                {
                    for (BlockType type : BlockType.values())
                    {
                        if (type.hasBlockItem())
                        {
                            output.accept(FBContent.byType(type));
                        }
                    }

                    output.accept(FBContent.BLOCK_FRAMING_SAW.value());
                    output.accept(FBContent.BLOCK_POWERED_FRAMING_SAW.value());

                    for (FramedToolType tool : FramedToolType.values())
                    {
                        output.accept(FBContent.toolByType(tool));
                    }

                    output.accept(FBContent.ITEM_FRAMED_REINFORCEMENT.value());
                    output.accept(FBContent.ITEM_PHANTOM_PASTE.value());
                    output.accept(FBContent.ITEM_GLOW_PASTE.value());
                })
                .build();
    }

    private FramedCreativeTab() { }
}
