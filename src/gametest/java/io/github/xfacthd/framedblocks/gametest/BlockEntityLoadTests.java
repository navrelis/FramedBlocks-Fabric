package io.github.xfacthd.framedblocks.gametest;

import net.minecraft.core.BlockPos;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.block.Blocks;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import io.github.xfacthd.framedblocks.common.FBContent;

public class BlockEntityLoadTests
{
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    @GameTest(maxTicks = 100)
    public void glowingDataLoadedAfterPlacementIsAppliedOnNextTick(GameTestHelper helper)
    {
        helper.setBlock(POS, FBContent.BLOCK_FRAMED_CUBE.value());
        loadGlowingData(helper);

        helper.assertBlockProperty(POS, FramedProperties.GLOWING, false);
        helper.succeedWhen(() -> helper.assertBlockProperty(POS, FramedProperties.GLOWING, true));
    }

    @GameTest(maxTicks = 100)
    public void blockEntityRemovedBeforeNextTickIsSkipped(GameTestHelper helper)
    {
        helper.setBlock(POS, FBContent.BLOCK_FRAMED_CUBE.value());
        loadGlowingData(helper);
        helper.setBlock(POS, Blocks.AIR);

        helper.runAfterDelay(3, () ->
        {
            helper.assertBlockPresent(Blocks.AIR, POS);
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void replacedBlockEntityIsLoadedIndependently(GameTestHelper helper)
    {
        helper.setBlock(POS, FBContent.BLOCK_FRAMED_CUBE.value());
        loadGlowingData(helper);
        helper.setBlock(POS, Blocks.AIR);
        helper.setBlock(POS, FBContent.BLOCK_FRAMED_CUBE.value());

        helper.runAfterDelay(3, () ->
        {
            helper.assertBlockProperty(POS, FramedProperties.GLOWING, false);
            helper.succeed();
        });
    }

    private static void loadGlowingData(GameTestHelper helper)
    {
        if (!(helper.getLevel().getBlockEntity(helper.absolutePos(POS)) instanceof FramedBlockEntity be))
        {
            throw new IllegalStateException("Framed cube has no framed block entity");
        }

        CompoundTag tag = new CompoundTag();
        tag.putBoolean("glowing", true);
        be.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
    }
}
