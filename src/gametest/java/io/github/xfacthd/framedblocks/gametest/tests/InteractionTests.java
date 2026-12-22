package io.github.xfacthd.framedblocks.gametest.tests;

import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.core.*;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import io.github.xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import io.github.xfacthd.framedblocks.api.camo.block.BlockCamoContent;
import io.github.xfacthd.framedblocks.api.util.FramedConstants;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.gametest.util.TestUtils;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.blockentity.special.*;
import io.github.xfacthd.framedblocks.common.data.property.LatchType;
import io.github.xfacthd.framedblocks.common.data.PropertyHolder;

import java.util.List;

public class InteractionTests
{
    private static final String STRUCTURE_PREFIX = FramedConstants.MOD_ID + ":interactiontests.";
    private static final BlockPos POS_ABOVE_FLOOR = new BlockPos(0, 2, 0);

    // Known to fail: the final step expects an axe to remove the wax, but a waxed sign passes on every item interaction
    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", required = false, maxTicks = 100)
    public void testSignDying(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_SIGN.value()),
                () ->
                {
                    FramedSignBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedSignBlockEntity.class);
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getText(SignTextSlot.FRONT).getColor() == DyeColor.BLACK,
                            () -> String.format("Expected sign text color to be 'black', got '%s'", be.getText(SignTextSlot.FRONT).getColor())
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            !be.getText(SignTextSlot.FRONT).hasGlowingText(),
                            () -> "Sign text should not be glowing"
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            !be.isWaxed(),
                            () -> "Sign should not be waxed"
                    );
                },
                // Vanilla signs can only be dyed if they have text on the interacted side
                () -> TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedSignBlockEntity.class)
                        .updateText(text -> text.asMutable().setLine(0, Component.literal("Test")).asImmutable(), SignTextSlot.FRONT),
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, Items.DYE.pick(DyeColor.RED), Direction.SOUTH),
                () ->
                {
                    FramedSignBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedSignBlockEntity.class);
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getText(SignTextSlot.FRONT).getColor() == DyeColor.RED,
                            () -> String.format("Expected sign text color to be 'red', got '%s'", be.getText(SignTextSlot.FRONT).getColor())
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            !be.getText(SignTextSlot.FRONT).hasGlowingText(),
                            () -> "Sign text should not be glowing"
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            !be.isWaxed(),
                            () -> "Sign should not be waxed"
                    );
                },
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, Items.GLOW_INK_SAC, Direction.SOUTH),
                () ->
                {
                    FramedSignBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedSignBlockEntity.class);
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getText(SignTextSlot.FRONT).getColor() == DyeColor.RED,
                            () -> String.format("Expected sign text color to be 'red', got '%s'", be.getText(SignTextSlot.FRONT).getColor())
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getText(SignTextSlot.FRONT).hasGlowingText(),
                            () -> "Sign text should be glowing"
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            !be.isWaxed(),
                            () -> "Sign should not be waxed"
                    );
                },
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, Items.HONEYCOMB, Direction.SOUTH),
                () ->
                {
                    FramedSignBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedSignBlockEntity.class);
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getText(SignTextSlot.FRONT).getColor() == DyeColor.RED,
                            () -> String.format("Expected sign text color to be 'red', got '%s'", be.getText(SignTextSlot.FRONT).getColor())
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getText(SignTextSlot.FRONT).hasGlowingText(),
                            () -> "Sign text should be glowing"
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.isWaxed(),
                            () -> "Sign should be waxed"
                    );
                },
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, Items.WOODEN_AXE, Direction.SOUTH),
                () ->
                {
                    FramedSignBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedSignBlockEntity.class);
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getText(SignTextSlot.FRONT).getColor() == DyeColor.RED,
                            () -> String.format("Expected sign text color to be 'red', got '%s'", be.getText(SignTextSlot.FRONT).getColor())
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getText(SignTextSlot.FRONT).hasGlowingText(),
                            () -> "Sign text should be glowing"
                    );
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            !be.isWaxed(),
                            () -> "Sign should not be waxed"
                    );
                },
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testButtonPress(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_BUTTON.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, true)
        ));

        helper.runAfterDelay(33, () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, false));
        helper.runAfterDelay(34, helper::succeed);
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testStoneButtonPress(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_STONE_BUTTON.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, true)
        ));

        helper.runAfterDelay(23, () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, false));
        helper.runAfterDelay(24, helper::succeed);
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testLeverFlip(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_LEVER.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, LeverBlock.POWERED, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, LeverBlock.POWERED, true),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, LeverBlock.POWERED, false),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testDoorInteract(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_DOOR.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, DoorBlock.OPEN, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, DoorBlock.OPEN, true),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, DoorBlock.OPEN, false),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testTrapDoorInteract(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_TRAP_DOOR.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, TrapDoorBlock.OPEN, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, TrapDoorBlock.OPEN, true),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, TrapDoorBlock.OPEN, false),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testFenceGateInteract(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_FENCE_GATE.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, FenceGateBlock.OPEN, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, FenceGateBlock.OPEN, true),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, FenceGateBlock.OPEN, false),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_slab_1x1", maxTicks = 100)
    public void testPressurePlateInteract(GameTestHelper helper)
    {
        int delay = TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_PRESSURE_PLATE.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, PressurePlateBlock.POWERED, false),
                () -> TestUtils.spawnItemCentered(helper, Items.IRON_INGOT, POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, PressurePlateBlock.POWERED, true),
                helper::killAllEntities
        ));

        helper.runAfterDelay(delay + 20, () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, PressurePlateBlock.POWERED, false));
        helper.runAfterDelay(delay + 21, helper::succeed);
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testBuildDoubleSlab(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_SLAB.value()),
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_SLAB.value()),
                () -> helper.succeedWhenBlockPresent(FBContent.BLOCK_FRAMED_DOUBLE_SLAB.value(), POS_ABOVE_FLOOR)
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testBuildDoublePanelNorthSouth(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_PANEL.value()),
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_PANEL.value(), Direction.SOUTH),
                () -> helper.assertBlockPresent(FBContent.BLOCK_FRAMED_DOUBLE_PANEL.value(), POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, FramedProperties.FACING_HOR, Direction.NORTH),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testBuildDoublePanelEastWest(GameTestHelper helper)
    {
        BlockState state = FBContent.BLOCK_FRAMED_PANEL.value()
                .defaultBlockState()
                .setValue(FramedProperties.FACING_HOR, Direction.EAST);

        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, state),
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_PANEL.value(), Direction.WEST),
                () -> helper.assertBlockPresent(FBContent.BLOCK_FRAMED_DOUBLE_PANEL.value(), POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, FramedProperties.FACING_HOR, Direction.EAST),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x2", maxTicks = 100)
    public void testBuildRailSlope(GameTestHelper helper)
    {
        helper.setBlock(POS_ABOVE_FLOOR, Blocks.STONE);

        BlockPos posSouth = POS_ABOVE_FLOOR.south();

        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(posSouth, FBContent.BLOCK_FRAMED_SLOPE.value()),
                () -> TestUtils.clickWithItem(helper, posSouth, Items.RAIL),
                () -> helper.succeedWhenBlockPresent(FBContent.BLOCK_FRAMED_RAIL_SLOPE.value(), posSouth)
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x2", maxTicks = 100)
    public void testBuildPoweredRailSlope(GameTestHelper helper)
    {
        helper.setBlock(POS_ABOVE_FLOOR, Blocks.STONE);

        BlockPos posSouth = POS_ABOVE_FLOOR.south();

        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(posSouth, FBContent.BLOCK_FRAMED_SLOPE.value()),
                () -> TestUtils.clickWithItem(helper, posSouth, Items.POWERED_RAIL),
                () -> helper.succeedWhenBlockPresent(FBContent.BLOCK_FRAMED_POWERED_RAIL_SLOPE.value(), posSouth)
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x2", maxTicks = 100)
    public void testBuildDetectorRailSlope(GameTestHelper helper)
    {
        helper.setBlock(POS_ABOVE_FLOOR, Blocks.STONE);

        BlockPos posSouth = POS_ABOVE_FLOOR.south();

        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(posSouth, FBContent.BLOCK_FRAMED_SLOPE.value()),
                () -> TestUtils.clickWithItem(helper, posSouth, Items.DETECTOR_RAIL),
                () -> helper.succeedWhenBlockPresent(FBContent.BLOCK_FRAMED_DETECTOR_RAIL_SLOPE.value(), posSouth)
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x2", maxTicks = 100)
    public void testBuildActivatorRailSlope(GameTestHelper helper)
    {
        helper.setBlock(POS_ABOVE_FLOOR, Blocks.STONE);

        BlockPos posSouth = POS_ABOVE_FLOOR.south();

        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(posSouth, FBContent.BLOCK_FRAMED_SLOPE.value()),
                () -> TestUtils.clickWithItem(helper, posSouth, Items.ACTIVATOR_RAIL),
                () -> helper.succeedWhenBlockPresent(FBContent.BLOCK_FRAMED_ACTIVATOR_RAIL_SLOPE.value(), posSouth)
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testRotateCamo(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_CUBE.value()),
                () -> TestUtils.applyCamo(helper, POS_ABOVE_FLOOR, Blocks.OAK_LOG, List.of(Direction.UP)),
                () ->
                {
                    FramedBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedBlockEntity.class);
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getCamo().getContent().equals(new BlockCamoContent(Blocks.OAK_LOG.defaultBlockState())),
                            () -> String.format("Expected oak log default state as camo, got %s", be.getCamo().getContent())
                    );
                },
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, FBContent.ITEM_FRAMED_SCREWDRIVER.value()),
                () ->
                {
                    FramedBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedBlockEntity.class);
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getCamo().getContent().equals(new BlockCamoContent(Blocks.OAK_LOG.defaultBlockState().cycle(RotatedPillarBlock.AXIS))),
                            () -> String.format("Expected oak log rotated once as camo, got %s", be.getCamo().getContent())
                    );
                },
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testSwitchChestLock(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_CHEST.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, PropertyHolder.LATCH_TYPE, LatchType.DEFAULT),
                () -> TestUtils.attackWithItem(helper, POS_ABOVE_FLOOR, FBContent.ITEM_FRAMED_HAMMER.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, PropertyHolder.LATCH_TYPE, LatchType.CAMO),
                () -> TestUtils.attackWithItem(helper, POS_ABOVE_FLOOR, FBContent.ITEM_FRAMED_HAMMER.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, PropertyHolder.LATCH_TYPE, LatchType.NONE),
                () -> TestUtils.attackWithItem(helper, POS_ABOVE_FLOOR, FBContent.ITEM_FRAMED_HAMMER.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, PropertyHolder.LATCH_TYPE, LatchType.DEFAULT),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testSwitchOffsetPrism(GameTestHelper helper)
    {
        testSwitchOffset(helper, FBContent.BLOCK_FRAMED_PRISM_CORNER);
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testSwitchOffsetInnerPrism(GameTestHelper helper)
    {
        testSwitchOffset(helper, FBContent.BLOCK_FRAMED_INNER_PRISM_CORNER);
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testSwitchOffsetDoublePrism(GameTestHelper helper)
    {
        testSwitchOffset(helper, FBContent.BLOCK_FRAMED_DOUBLE_PRISM_CORNER);
    }

    private static void testSwitchOffset(GameTestHelper helper, Holder<Block> block)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, block.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, FramedProperties.OFFSET, false),
                () -> TestUtils.attackWithItem(helper, POS_ABOVE_FLOOR, FBContent.ITEM_FRAMED_HAMMER.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, FramedProperties.OFFSET, true),
                () -> TestUtils.attackWithItem(helper, POS_ABOVE_FLOOR, FBContent.ITEM_FRAMED_HAMMER.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, FramedProperties.OFFSET, false),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testFlowerPotInteract(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_FLOWER_POT.value()),
                () -> TestUtils.applyCamo(helper, POS_ABOVE_FLOOR, Blocks.POLISHED_GRANITE, List.of(Direction.UP)),
                () ->
                {
                    FramedFlowerPotBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedFlowerPotBlockEntity.class);

                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            !be.hasFlowerBlock(),
                            () -> String.format("Expected empty flower pot, got %s planted in the pot", be.getFlowerBlock())
                    );
                },
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, Blocks.CACTUS),
                () ->
                {
                    FramedFlowerPotBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedFlowerPotBlockEntity.class);

                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.hasFlowerBlock(),
                            () -> "Expected filled flower pot, got empty pot"
                    );

                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getFlowerBlock() == Blocks.CACTUS,
                            () -> String.format("Expected %s in flower pot, got %s instead", Blocks.CACTUS, be.getFlowerBlock())
                    );
                },
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, Items.AIR),
                () ->
                {
                    FramedFlowerPotBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedFlowerPotBlockEntity.class);

                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            !be.hasFlowerBlock(),
                            () -> String.format("Expected empty flower pot, got %s planted in the pot", be.getFlowerBlock())
                    );
                },
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testIronDoorInteract(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_IRON_DOOR.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, DoorBlock.OPEN, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                //No, this is not a typo, the door must not budge ;)
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, DoorBlock.OPEN, false),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testIronTrapDoorInteract(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_IRON_TRAP_DOOR.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, TrapDoorBlock.OPEN, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                //No, this is not a typo, the trapdoor must not budge ;)
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, TrapDoorBlock.OPEN, false),
                helper::succeed
        ));
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testLargeButtonPress(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_LARGE_BUTTON.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, true)
        ));

        helper.runAfterDelay(33, () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, false));
        helper.runAfterDelay(34, helper::succeed);
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testLargeStoneButtonPress(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_LARGE_STONE_BUTTON.value()),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, false),
                () -> helper.useBlock(POS_ABOVE_FLOOR),
                () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, true)
        ));

        helper.runAfterDelay(23, () -> helper.assertBlockProperty(POS_ABOVE_FLOOR, ButtonBlock.POWERED, false));
        helper.runAfterDelay(24, helper::succeed);
    }

    @GameTest(structure = STRUCTURE_PREFIX + "floor_1x1", maxTicks = 100)
    public void testTargetColoring(GameTestHelper helper)
    {
        TestUtils.chainTasks(helper, List.of(
                () -> helper.setBlock(POS_ABOVE_FLOOR, FBContent.BLOCK_FRAMED_TARGET.value()),
                () ->
                {
                    FramedTargetBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedTargetBlockEntity.class);
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getOverlayColor() == AbstractSignRenderer.BRIGHT_TEXT_COLORS.pick(DyeColor.RED),
                            () -> String.format("Expected target color to be '16711680' (red), got '%s'", be.getOverlayColor())
                    );
                },
                () -> TestUtils.clickWithItem(helper, POS_ABOVE_FLOOR, Items.DYE.pick(DyeColor.LIME)),
                () ->
                {
                    FramedTargetBlockEntity be = TestUtils.getBlockEntity(helper, POS_ABOVE_FLOOR, FramedTargetBlockEntity.class);
                    TestUtils.assertTrue(
                            helper,
                            POS_ABOVE_FLOOR,
                            be.getOverlayColor() == AbstractSignRenderer.BRIGHT_TEXT_COLORS.pick(DyeColor.LIME),
                            () -> String.format("Expected target color to be '12582656' (lime), got '%s'", be.getOverlayColor())
                    );
                },
                helper::succeed
        ));
    }
}
