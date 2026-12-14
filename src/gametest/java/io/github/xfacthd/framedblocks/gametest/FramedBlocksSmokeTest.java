package io.github.xfacthd.framedblocks.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import io.github.xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import io.github.xfacthd.framedblocks.common.FBContent;

public class FramedBlocksSmokeTest
{
    @GameTest(maxTicks = 100)
    public void placeFramedCube(GameTestHelper helper)
    {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_CUBE.value());
        helper.assertBlockEntityData(pos, FramedBlockEntity.class, be -> true, () -> Component.literal("Framed cube has no framed block entity"));
        helper.succeed();
    }
}
