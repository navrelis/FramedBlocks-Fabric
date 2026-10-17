package io.github.xfacthd.framedblocks.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import io.github.xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import io.github.xfacthd.framedblocks.common.FBContent;

public class FramedBlocksSmokeTest implements FabricGameTest
{
    @GameTest(template = EMPTY_STRUCTURE)
    public void placeFramedCube(GameTestHelper helper)
    {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_CUBE.value());
        helper.assertBlockEntityData(pos, be -> be instanceof FramedBlockEntity, () -> "Framed cube has no framed block entity");
        helper.succeed();
    }
}
