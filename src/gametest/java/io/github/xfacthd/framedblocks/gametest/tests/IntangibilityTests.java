package io.github.xfacthd.framedblocks.gametest.tests;

import com.google.common.base.Preconditions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.block.IBlockType;
import io.github.xfacthd.framedblocks.api.util.FramedConstants;
import io.github.xfacthd.framedblocks.gametest.util.ConfigOverrides;
import io.github.xfacthd.framedblocks.gametest.util.GeneratedTests;
import io.github.xfacthd.framedblocks.gametest.util.TestUtils;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.common.data.BlockType;

import java.util.*;

public final class IntangibilityTests
{
    private static final String STRUCTURE_NAME = FramedConstants.MOD_ID + ":floor_slab_1x1";

    /**
     * Generates one test per block type that can be made intangible
     */
    public static List<GeneratedTests.Entry> generateTests(String modId)
    {
        return Arrays.stream(BlockType.values())
                .filter(BlockType::allowMakingIntangible)
                .map(type -> new GeneratedTests.Entry(
                        GeneratedTests.id(modId, getTestName(type)),
                        ResourceLocation.parse(STRUCTURE_NAME),
                        100,
                        true,
                        helper ->
                        {
                            ConfigOverrides.enableIntangibilityDuringTest(helper);
                            TestUtils.testBlockIntangibility(helper, resolveTestState(helper, type));
                        }
                ))
                .toList();
    }

    private static BlockState resolveTestState(GameTestHelper helper, BlockType type)
    {
        Block block = BuiltInRegistries.BLOCK.getValue(Utils.id(type.getName()));
        if (block == Blocks.AIR)
        {
            throw helper.assertionException("Block for type '" + type.getName() + "' is not registered");
        }
        return getTestState(block);
    }

    private static BlockState getTestState(Block block)
    {
        Preconditions.checkArgument(block instanceof IFramedBlock, "Invalid test block: " + block);

        IBlockType type = ((IFramedBlock) block).getBlockType();
        return block.defaultBlockState();
    }

    private static String getTestName(BlockType type)
    {
        return String.format("intangibilitytests.test_%s", type.getName());
    }
}
