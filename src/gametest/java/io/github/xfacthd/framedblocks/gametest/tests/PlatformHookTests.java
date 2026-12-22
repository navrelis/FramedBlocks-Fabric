package io.github.xfacthd.framedblocks.gametest.tests;

import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.gametest.util.TestUtils;

import java.util.List;

/**
 * Server-side behaviour of the Fabric replacements for the NeoForge block hooks (fire, plant survival, explosion
 * resistance, friction, ladders, map colour) and the rail power propagation of the framed fancy rails. The hooks are
 * reached through the vanilla code paths (mixins), not by calling the hook methods directly
 */
public class PlatformHookTests
{
    private static final BlockPos CUBE = new BlockPos(2, 2, 2);
    private static final BlockPos OTHER_CUBE = new BlockPos(2, 2, 5);

    @GameTest(maxTicks = 40)
    public void fireSurvivesNextToFlammableCamoOnly(GameTestHelper helper)
    {
        placeCube(helper, CUBE, Blocks.OAK_PLANKS);
        placeCube(helper, OTHER_CUBE, Blocks.STONE);

        BlockState fire = Blocks.FIRE.defaultBlockState();
        ServerLevel level = helper.getLevel();
        helper.assertTrue(
                fire.canSurvive(level, helper.absolutePos(CUBE.east())),
                Component.literal("Fire next to a framed cube with a wood camo can not survive, FireBlock does not see the camo as flammable")
        );
        helper.assertFalse(
                fire.canSurvive(level, helper.absolutePos(OTHER_CUBE.east())),
                Component.literal("Fire next to a framed cube with a stone camo can survive, FireBlock sees the cube as flammable")
        );
        helper.succeed();
    }

    @GameTest(maxTicks = 40)
    public void saplingSurvivesOnDirtCamoOnly(GameTestHelper helper)
    {
        BlockState sapling = Blocks.OAK_SAPLING.defaultBlockState();
        ServerLevel level = helper.getLevel();

        helper.setBlock(CUBE, FBContent.BLOCK_FRAMED_CUBE.value());
        helper.assertFalse(sapling.canSurvive(level, helper.absolutePos(CUBE.above())), Component.literal("Sapling survives on a framed cube without camo"));

        TestUtils.applyCamo(helper, CUBE, Blocks.DIRT, List.of(Direction.UP));
        helper.assertTrue(sapling.canSurvive(level, helper.absolutePos(CUBE.above())), Component.literal("Sapling does not survive on a framed cube with a dirt camo"));

        placeCube(helper, OTHER_CUBE, Blocks.STONE);
        helper.assertFalse(sapling.canSurvive(level, helper.absolutePos(OTHER_CUBE.above())), Component.literal("Sapling survives on a framed cube with a stone camo"));
        helper.succeed();
    }

    @GameTest(maxTicks = 40)
    public void cactusSurvivesOnSandCamoOnly(GameTestHelper helper)
    {
        BlockState cactus = Blocks.CACTUS.defaultBlockState();
        ServerLevel level = helper.getLevel();

        placeCube(helper, CUBE, Blocks.SAND);
        helper.assertTrue(cactus.canSurvive(level, helper.absolutePos(CUBE.above())), Component.literal("Cactus does not survive on a framed cube with a sand camo"));

        placeCube(helper, OTHER_CUBE, Blocks.STONE);
        helper.assertFalse(cactus.canSurvive(level, helper.absolutePos(OTHER_CUBE.above())), Component.literal("Cactus survives on a framed cube with a stone camo"));
        helper.succeed();
    }

    @GameTest(maxTicks = 40)
    public void explosionResistanceFollowsCamo(GameTestHelper helper)
    {
        placeCube(helper, CUBE, Blocks.OBSIDIAN);
        placeCube(helper, OTHER_CUBE, Blocks.DIRT);

        ServerLevel level = helper.getLevel();
        ExplosionDamageCalculator calculator = new ExplosionDamageCalculator();
        Explosion explosion = new ServerExplosion(
                level, null, Explosion.getDefaultDamageSource(level, null), calculator, Vec3.ZERO, 4F, false, Explosion.BlockInteraction.DESTROY
        );
        float obsidian = resistance(helper, calculator, explosion, CUBE);
        float dirt = resistance(helper, calculator, explosion, OTHER_CUBE);
        helper.assertTrue(
                obsidian > dirt,
                Component.literal("Explosion resistance of the cube with obsidian camo (" + obsidian + ") is not larger than with dirt camo (" + dirt + ")")
        );
        helper.succeed();
    }

    @GameTest(maxTicks = 40)
    public void itemFrictionFollowsCamo(GameTestHelper helper)
    {
        // A strip of cubes long enough to keep the items on the same camo for the whole test
        for (int x = 0; x < 8; x++)
        {
            placeCube(helper, new BlockPos(x, 1, 2), Blocks.BLUE_ICE);
            placeCube(helper, new BlockPos(x, 1, 5), Blocks.STONE);
        }

        ItemEntity onIce = helper.spawnItem(Items.STICK, new Vec3(0.5, 2.0, 2.5));
        ItemEntity onStone = helper.spawnItem(Items.STICK, new Vec3(0.5, 2.0, 5.5));
        onIce.setDeltaMovement(0.5, 0, 0);
        onStone.setDeltaMovement(0.5, 0, 0);

        helper.runAfterDelay(8, () ->
        {
            double iceSpeed = onIce.getDeltaMovement().x;
            double stoneSpeed = onStone.getDeltaMovement().x;
            helper.assertTrue(
                    iceSpeed > stoneSpeed * 4D,
                    Component.literal("Item on the cubes with the blue ice camo (" + iceSpeed + ") does not slide much further than the one on the stone camo (" + stoneSpeed + ")")
            );
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 40)
    public void framedLadderIsClimbable(GameTestHelper helper)
    {
        helper.setBlock(CUBE, FBContent.BLOCK_FRAMED_LADDER.value());
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, CUBE);
        helper.assertTrue(pig.onClimbable(), Component.literal("Entity inside of a framed ladder is not climbing"));

        Pig other = helper.spawnWithNoFreeWill(EntityType.PIG, OTHER_CUBE);
        helper.assertFalse(other.onClimbable(), Component.literal("Entity in empty space is climbing"));
        helper.succeed();
    }

    @GameTest(maxTicks = 40)
    public void mapColorFollowsCamo(GameTestHelper helper)
    {
        placeCube(helper, CUBE, Blocks.RED_WOOL);
        BlockState state = helper.getBlockState(CUBE);
        MapColor color = state.getMapColor(helper.getLevel(), helper.absolutePos(CUBE));
        helper.assertTrue(color == MapColor.COLOR_RED, Component.literal("Map color of a cube with red wool camo is " + color + ", expected the color of the camo"));
        helper.succeed();
    }

    @GameTest(maxTicks = 60)
    public void poweredRailPowerPropagatesThroughFramedRails(GameTestHelper helper)
    {
        for (int x = 0; x < 8; x++)
        {
            helper.setBlock(new BlockPos(x, 1, 2), Blocks.STONE);
        }
        BlockPos framedFirst = new BlockPos(2, 2, 2);
        BlockPos vanilla = new BlockPos(3, 2, 2);
        BlockPos framedSecond = new BlockPos(4, 2, 2);
        BlockPos activator = new BlockPos(5, 2, 2);
        helper.setBlock(framedFirst, FBContent.BLOCK_FRAMED_FANCY_POWERED_RAIL.value());
        helper.setBlock(vanilla, Blocks.POWERED_RAIL);
        helper.setBlock(framedSecond, FBContent.BLOCK_FRAMED_FANCY_POWERED_RAIL.value());
        helper.setBlock(activator, Blocks.ACTIVATOR_RAIL);
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);

        helper.runAfterDelay(10, () ->
        {
            helper.assertBlockProperty(framedFirst, BlockStateProperties.POWERED, true);
            helper.assertBlockProperty(vanilla, BlockStateProperties.POWERED, true);
            helper.assertBlockProperty(framedSecond, BlockStateProperties.POWERED, true);
            helper.assertBlockProperty(activator, BlockStateProperties.POWERED, false);
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 40)
    public void brushRemovesGlowstoneWhileSneaking(GameTestHelper helper)
    {
        helper.setBlock(CUBE, FBContent.BLOCK_FRAMED_CUBE.value());
        TestUtils.clickWithItem(helper, CUBE, Items.GLOWSTONE_DUST);
        helper.assertBlockProperty(CUBE, FramedProperties.GLOWING, true);

        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setShiftKeyDown(true);
        ItemStack brush = new ItemStack(Items.BRUSH);
        player.setItemInHand(InteractionHand.MAIN_HAND, brush);
        BlockPos absPos = helper.absolutePos(CUBE);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false);

        InteractionResult result = player.gameMode.useItemOn(player, helper.getLevel(), brush, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(result.consumesAction(), Component.literal("Using a brush on a glowing framed cube while sneaking did not consume the action, got " + result));
        helper.assertBlockProperty(CUBE, FramedProperties.GLOWING, false);
        helper.succeed();
    }

    private static void placeCube(GameTestHelper helper, BlockPos pos, Block camo)
    {
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_CUBE.value());
        TestUtils.applyCamo(helper, pos, camo, List.of(Direction.UP));
    }

    private static float resistance(GameTestHelper helper, ExplosionDamageCalculator calculator, Explosion explosion, BlockPos pos)
    {
        BlockPos absPos = helper.absolutePos(pos);
        BlockState state = helper.getBlockState(pos);
        return calculator.getBlockExplosionResistance(explosion, helper.getLevel(), absPos, state, state.getFluidState()).orElse(-1F);
    }

}
