package io.github.xfacthd.framedblocks.gametest.tests;

import com.google.common.base.Preconditions;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.block.IBlockType;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.util.FramedConstants;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.common.data.BlockType;
import io.github.xfacthd.framedblocks.common.data.PropertyHolder;
import io.github.xfacthd.framedblocks.common.data.property.HorizontalRotation;
import io.github.xfacthd.framedblocks.gametest.util.TestUtils;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

/**
 * Per-position light emission of every framed block that does not emit light by itself: base emission, glowing camo,
 * camo removal, glowstone dust with and without (non-)solid camo.
 * <p>
 * Fabric's game test API for 1.21.11 has no test generators, the 1.21.1 port's one-test-per-block-type generator is
 * therefore replaced by a single test which checks one block type per tick at the same position. Each block type
 * replaces the previous one (which ends glowing at level 15), so replacing a glowing framed block is covered as well.
 * Light changes are awaited synchronously within the tick (the light engine runs on a worker thread while the test
 * server ticks as fast as it can), failures are collected and reported together with the failing block types
 */
public class LightSourceTests
{
    private static final String STRUCTURE_NAME = FramedConstants.MOD_ID + ":lightsourcetests.box";
    private static final BlockPos EMISSION_BLOCK = new BlockPos(1, 2, 1);
    private static final BlockPos EMISSION_LIGHT = new BlockPos(1, 3, 1);
    private static final long LIGHT_TIMEOUT_SECONDS = 10;
    private static final long LIGHT_TIMEOUT_NANOS = TimeUnit.SECONDS.toNanos(LIGHT_TIMEOUT_SECONDS);
    private static final long LIGHT_POLL_INTERVAL_NANOS = TimeUnit.MICROSECONDS.toNanos(100);

    @GameTest(structure = STRUCTURE_NAME, setupTicks = 20, maxTicks = 1200)
    public void allNonEmittingBlockTypes(GameTestHelper helper)
    {
        List<BlockState> states = Arrays.stream(BlockType.values())
                .map(LightSourceTests::resolveTestState)
                .filter(LightSourceTests::isNotSelfEmitting)
                .toList();
        helper.assertTrue(!states.isEmpty(), Component.literal("No block types to test"));

        List<String> failures = new ArrayList<>();
        int[] index = { 0 };
        helper.onEachTick(() ->
        {
            if (index[0] > states.size())
            {
                return;
            }
            if (index[0] == states.size())
            {
                index[0]++;
                if (failures.isEmpty())
                {
                    helper.succeed();
                }
                else
                {
                    helper.fail(String.format(
                            "%d of %d block types failed:\n%s", failures.size(), states.size(), String.join("\n", failures)
                    ));
                }
                return;
            }

            BlockState state = states.get(index[0]++);
            try
            {
                testBlockType(helper, state);
            }
            catch (GameTestAssertException e)
            {
                failures.add(BuiltInRegistries.BLOCK.getKey(state.getBlock()) + ": " + e.getMessage());
            }
        });
    }

    /**
     * Same sequence as {@code TestUtils#testBlockLightEmission()}, run synchronously
     */
    private static void testBlockType(GameTestHelper helper, BlockState state)
    {
        int glowstoneLight = Blocks.GLOWSTONE.defaultBlockState().getLightEmission();
        List<Direction> camoSides = getCamoSides(state.getBlock());

        // Remove remnants of multi-block types (e.g. the upper half of a door) at the measured position
        helper.setBlock(EMISSION_LIGHT, Blocks.AIR);
        // Some block types deliberately keep the block entity of the block they replace (e.g. bars and panes, which
        // can be swapped for each other without losing their data), the flags of the previous type would leak into
        // the next one
        if (state.shouldChangedStateKeepBlockEntity(helper.getBlockState(EMISSION_BLOCK)))
        {
            helper.setBlock(EMISSION_BLOCK, Blocks.AIR);
        }
        helper.setBlock(EMISSION_BLOCK, state);
        awaitLight(helper);
        // Base emission, also covers replacing the glowing block of the previous type
        assertEmission(helper, "base emission", 0);

        TestUtils.applyCamo(helper, EMISSION_BLOCK, Blocks.GLOWSTONE, camoSides);
        awaitLight(helper);
        assertEmission(helper, "Camo emission", glowstoneLight);

        TestUtils.applyCamo(helper, EMISSION_BLOCK, Blocks.AIR, camoSides);
        awaitLight(helper);
        assertEmission(helper, "Camo emission reset", 0);

        TestUtils.clickWithItem(helper, EMISSION_BLOCK, Items.GLOWSTONE_DUST);
        awaitLight(helper);
        assertEmission(helper, "Glowstone dust without camo", 15);

        TestUtils.applyCamo(helper, EMISSION_BLOCK, Blocks.GLASS, camoSides);
        awaitLight(helper);
        assertEmission(helper, "Glowstone dust with non-solid camo", 15);

        TestUtils.applyCamo(helper, EMISSION_BLOCK, Blocks.AIR, camoSides);
        awaitLight(helper);
        assertEmission(helper, "Glowstone dust after non-solid camo removed", 15);

        TestUtils.applyCamo(helper, EMISSION_BLOCK, Blocks.GRANITE, camoSides);
        awaitLight(helper);
        assertEmission(helper, "Glowstone dust with solid camo", 15);

        TestUtils.applyCamo(helper, EMISSION_BLOCK, Blocks.AIR, camoSides);
        awaitLight(helper);
        assertEmission(helper, "Glowstone dust after solid camo removed", 15);
    }

    private static void assertEmission(GameTestHelper helper, String step, int light)
    {
        try
        {
            TestUtils.assertBlockLightEmission(helper, EMISSION_BLOCK, EMISSION_LIGHT, light);
        }
        catch (GameTestAssertException e)
        {
            throw new GameTestAssertException(
                    Component.literal("[" + step + "] " + e.getMessage() + " (camos: " + TestUtils.describeCamos(helper, EMISSION_BLOCK) + ")"),
                    (int) helper.getTick()
            );
        }
    }

    /**
     * Blocks the server thread until the light engine processed all light updates queued so far for the test chunk
     */
    private static void awaitLight(GameTestHelper helper)
    {
        BlockPos pos = helper.absolutePos(EMISSION_BLOCK);
        ThreadedLevelLightEngine lightEngine = helper.getLevel().getChunkSource().getLightEngine();
        CompletableFuture<?> future = lightEngine.waitForPendingTasks(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())
        );
        long start = System.nanoTime();
        while (!future.isDone())
        {
            if (System.nanoTime() - start > LIGHT_TIMEOUT_NANOS)
            {
                throw new GameTestAssertException(Component.literal(String.format(
                        "Light engine did not process the pending light updates within %d seconds", LIGHT_TIMEOUT_SECONDS
                )), (int) helper.getTick());
            }
            // Queued light tasks are only processed once an update is scheduled, which is otherwise done by the server thread
            lightEngine.tryScheduleUpdate();
            LockSupport.parkNanos(LIGHT_POLL_INTERVAL_NANOS);
        }
    }

    /**
     * Torches and lanterns emit light by themselves (cached state emission), their combined emission is not covered here
     */
    private static boolean isNotSelfEmitting(BlockState state)
    {
        return state.getLightEmission() == 0;
    }

    private static BlockState resolveTestState(BlockType type)
    {
        Block block = BuiltInRegistries.BLOCK.getValue(Utils.id(type.getName()));
        if (block == Blocks.AIR)
        {
            throw new IllegalStateException("Block for type '" + type.getName() + "' is not registered");
        }
        return getTestState(block);
    }

    private static BlockState getTestState(Block block)
    {
        Preconditions.checkArgument(block instanceof IFramedBlock);

        IBlockType type = ((IFramedBlock) block).getBlockType();
        BlockState state = block.defaultBlockState();
        return switch ((BlockType) type)
        {
            case FRAMED_INV_DOUBLE_CORNER_SLOPE_PANEL,
                 FRAMED_INV_DOUBLE_CORNER_SLOPE_PANEL_W,
                 FRAMED_EXT_INNER_DOUBLE_CORNER_SLOPE_PANEL,
                 FRAMED_STACKED_CORNER_SLOPE_PANEL_W,
                 FRAMED_STACKED_INNER_CORNER_SLOPE_PANEL_W
                    -> state.setValue(FramedProperties.FACING_HOR, Direction.SOUTH);
            case FRAMED_EXT_INNER_DOUBLE_CORNER_SLOPE_PANEL_W
                    -> state.setValue(PropertyHolder.ROTATION, HorizontalRotation.RIGHT);
            default -> state;
        };
    }

    private static List<Direction> getCamoSides(Block block)
    {
        Preconditions.checkArgument(block instanceof IFramedBlock);

        IBlockType type = ((IFramedBlock) block).getBlockType();
        if (!type.isDoubleBlock() || !(type instanceof BlockType))
        {
            return List.of(Direction.UP);
        }

        return switch ((BlockType) type)
        {
            case FRAMED_DIVIDED_SLAB,
                 FRAMED_DIVIDED_BOARD,
                 FRAMED_DOUBLE_PANEL,
                 FRAMED_DOUBLE_SLOPE_PANEL,
                 FRAMED_INV_DOUBLE_SLOPE_PANEL,
                 FRAMED_EXTENDED_DOUBLE_SLOPE_PANEL,
                 FRAMED_FLAT_DOUBLE_SLOPE_PANEL_CORNER,
                 FRAMED_FLAT_INV_DOUBLE_SLOPE_PANEL_CORNER,
                 FRAMED_FLAT_EXT_DOUBLE_SLOPE_PANEL_CORNER,
                 FRAMED_FLAT_EXT_INNER_DOUBLE_SLOPE_PANEL_CORNER,
                 FRAMED_STACKED_SLOPE_PANEL,
                 FRAMED_FLAT_STACKED_SLOPE_PANEL_CORNER,
                 FRAMED_FLAT_STACKED_INNER_SLOPE_PANEL_CORNER,
                 FRAMED_SMALL_DOUBLE_CORNER_SLOPE_PANEL_W,
                 FRAMED_EXT_DOUBLE_CORNER_SLOPE_PANEL,
                 FRAMED_EXT_DOUBLE_CORNER_SLOPE_PANEL_W,
                 FRAMED_EXT_INNER_DOUBLE_CORNER_SLOPE_PANEL_W,
                 FRAMED_STACKED_CORNER_SLOPE_PANEL,
                 FRAMED_STACKED_INNER_CORNER_SLOPE_PANEL,
                 FRAMED_VERTICAL_DOUBLE_HALF_SLOPE -> List.of(Direction.NORTH, Direction.SOUTH);

            case FRAMED_DIVIDED_PANEL_VERTICAL,
                 FRAMED_DIVIDED_SLOPE,
                 FRAMED_DIVIDED_STAIRS,
                 FRAMED_SLICED_STAIRS_SLAB,
                 FRAMED_VERTICAL_SLICED_STAIRS -> List.of(Direction.EAST, Direction.WEST);

            case FRAMED_CHECKERED_SLAB -> List.of(Direction.NORTH, Direction.WEST);

            default -> List.of(Direction.DOWN, Direction.UP);
        };
    }
}
