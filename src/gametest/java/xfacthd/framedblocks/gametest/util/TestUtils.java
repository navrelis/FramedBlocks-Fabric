package xfacthd.framedblocks.gametest.util;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.slf4j.Logger;
import xfacthd.framedblocks.api.FramedBlocksAPI;
import xfacthd.framedblocks.api.block.*;
import xfacthd.framedblocks.api.block.render.FramedBlockRenderProperties;
import xfacthd.framedblocks.api.block.render.IClientBlockEffects;
import xfacthd.framedblocks.api.util.*;
import xfacthd.framedblocks.client.render.particle.ClientBlockEffects;
import xfacthd.framedblocks.common.util.EventHandler;
import xfacthd.framedblocks.platform.Platform;
import xfacthd.framedblocks.platform.light.AuxLight;
import xfacthd.framedblocks.platform.util.BlockHooks;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class TestUtils
{
    /** GameTestHelper has no assertTrue before 1.19.3 */
    public static void assertTrue(net.minecraft.gametest.framework.GameTestHelper helper, boolean condition, String message)
    {
        if (!condition)
        {
            helper.fail(message);
        }
    }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final BlockPos OCCLUSION_BLOCK_TOP_BOTTOM = new BlockPos(1, 3, 1);
    private static final BlockPos OCCLUSION_BLOCK_SIDE = new BlockPos(1, 2, 2);
    private static final BlockPos OCCLUSION_LIGHT_TOP = new BlockPos(1, 4, 1);
    private static final BlockPos OCCLUSION_LIGHT_BOTTOM = new BlockPos(1, 2, 1);
    private static final BlockPos OCCLUSION_LIGHT_SIDE = new BlockPos(1, 2, 3);
    private static final BlockPos EMISSION_BLOCK = new BlockPos(1, 2, 1);
    private static final BlockPos EMISSION_LIGHT = new BlockPos(1, 3, 1);
    private static final BlockPos INTANGIBILITY_BLOCK = new BlockPos(0, 1, 0);
    private static final BlockPos BEACON_TINT_BLOCK = new BlockPos(0, 1, 0);
    private static final BlockPos BEACON_TINT_BEACON = new BlockPos(0, 0, 0);
    private static final Predicate<float[]> BEACON_PREDICATE_RED = arr -> Arrays.equals(arr, DyeColor.RED.getTextureDiffuseColors());
    private static final String BEACON_COLOR_TEXT_RED = Arrays.toString(DyeColor.RED.getTextureDiffuseColors());
    private static final long LIGHT_TIMEOUT_SECONDS = 2;
    private static final long LIGHT_TIMEOUT_NANOS = TimeUnit.SECONDS.toNanos(LIGHT_TIMEOUT_SECONDS);
    private static final long LIGHT_POLL_INTERVAL_NANOS = TimeUnit.MICROSECONDS.toNanos(100);

    public static boolean assertFramedBlock(GameTestHelper helper, Block block)
    {
        if (!(block instanceof IFramedBlock))
        {
            helper.fail(String.format("Expected instance of IFramedBlock, got %s", Registry.BLOCK.getKey(block)));
            return false;
        }
        return true;
    }

    public static void applyCamo(GameTestHelper helper, BlockPos pos, Block camo, List<Direction> camoSides)
    {
        Map<Direction, Block> camos = new LinkedHashMap<>();
        camoSides.forEach(side -> camos.put(side, camo));
        applyCamo(helper, pos, camos);
    }

    public static void applyCamo(GameTestHelper helper, BlockPos pos, Map<Direction, Block> camos)
    {
        BlockPos absPos = helper.absolutePos(pos);
        Player player = helper.makeMockPlayer();

        int count = 0;
        boolean firstSecondary = false;
        for (Map.Entry<Direction, Block> entry : camos.entrySet())
        {
            Direction side = entry.getKey();
            Block camo = entry.getValue();

            Item item = camo == Blocks.AIR ? Utils.FRAMED_HAMMER.get() : camo.asItem();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));

            Vec3 hitVec = switch (count)
            {
                case 0 -> Vec3.atCenterOf(absPos).add(-.1, -.1, -.1);
                case 1 -> Vec3.atCenterOf(absPos).add(.1, .1, .1);
                default -> Vec3.atCenterOf(absPos);
            };
            // ray based double blocks: the fixed points can both hit the same half, search one that hits the other half
            if (count == 1 && helper.getLevel().getBlockEntity(absPos) instanceof xfacthd.framedblocks.common.blockentity.FramedRayDoubleBlockEntity be)
            {
                hitVec = findHit(be, absPos, side, !firstSecondary, hitVec);
            }
            else if (count == 0 && helper.getLevel().getBlockEntity(absPos) instanceof xfacthd.framedblocks.common.blockentity.FramedRayDoubleBlockEntity be)
            {
                firstSecondary = be.debugHitSecondary(new BlockHitResult(hitVec, side, absPos, true));
            }
            InteractionResult result = helper.getBlockState(pos).use(
                    helper.getLevel(),
                    player,
                    InteractionHand.MAIN_HAND,
                    new BlockHitResult(hitVec, side, absPos, true)
            );
            count++;

            if (!result.shouldAwardStats())
            {
                helper.fail(String.format(
                        "Camo application on side '%s' of block '%s' failed", side, helper.getBlockState(pos)
                ), pos);
            }
        }
    }

    public static void clickWithItem(GameTestHelper helper, BlockPos pos, ItemLike item)
    {
        clickWithItem(helper, pos, item, Direction.UP, false);
    }

    public static void clickWithItem(GameTestHelper helper, BlockPos pos, ItemLike item, boolean sneak)
    {
        clickWithItem(helper, pos, item, Direction.UP, sneak);
    }

    public static void clickWithItem(GameTestHelper helper, BlockPos pos, ItemLike item, Direction side)
    {
        clickWithItem(helper, pos, item, side, false);
    }

    public static void clickWithItem(GameTestHelper helper, BlockPos pos, ItemLike item, Direction side, boolean sneak)
    {
        BlockPos absPos = helper.absolutePos(pos);

        Player player = helper.makeMockPlayer();
        player.setPos(net.minecraft.world.phys.Vec3.atCenterOf(absPos.relative(side)));
        player.setShiftKeyDown(sneak);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));

        InteractionResult result = helper.getBlockState(pos).use(
                helper.getLevel(),
                player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absPos), side, absPos, true)
        );

        if (!result.shouldAwardStats())
        {
            helper.fail(String.format("Interaction with block %s failed", helper.getBlockState(pos)), pos);
        }
    }

    public static void attackWithItem(GameTestHelper helper, BlockPos pos, ItemLike item)
    {
        Player player = helper.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));

        EventHandler.onBlockLeftClick(player, helper.getLevel(), InteractionHand.MAIN_HAND, helper.absolutePos(pos), Direction.UP);
    }

    /**
     * Chains the given task with a delay of one tick between each task
     * @param helper The GameTestHelper of the running test
     * @param tasks The list of tasks to schedule
     * @return Returns the delay of the last task + 1 tick
     */
    public static int chainTasks(GameTestHelper helper, List<TestRunnable> tasks)
    {
        return chainTasks(helper, tasks, 0);
    }

    /**
     * Chains the given task with a delay of one tick between each task
     * @param helper The GameTestHelper of the running test
     * @param tasks The list of tasks to schedule
     * @param initialDelay The delay in ticks the task chain starts at
     * @return Returns the delay of the last task + 1 tick
     */
    public static int chainTasks(GameTestHelper helper, List<TestRunnable> tasks, int initialDelay)
    {
        int delay = initialDelay;
        for (TestRunnable task : tasks)
        {
            helper.runAfterDelay(delay, task);
            delay += task.getDuration();
        }
        return delay;
    }

    public static <T extends BlockEntity> T getBlockEntity(GameTestHelper helper, BlockPos relPos, Class<T> beClass)
    {
        BlockEntity be = helper.getBlockEntity(relPos);
        if (be == null)
        {
            throw new GameTestAssertPosException(
                    String.format("Expected %s, got null", beClass.getSimpleName()),
                    helper.absolutePos(relPos),
                    relPos,
                    helper.getTick()
            );
        }

        if (!beClass.isInstance(be))
        {
            throw new GameTestAssertPosException(
                    String.format("Expected %s, got %s", beClass.getSimpleName(), be.getClass().getSimpleName()),
                    helper.absolutePos(relPos),
                    relPos,
                    helper.getTick()
            );
        }

        return beClass.cast(be);
    }

    public static void assertTrue(GameTestHelper helper, BlockPos relPos, boolean value, Supplier<String> message)
    {
        if (!value)
        {
            throw new GameTestAssertPosException(message.get(), helper.absolutePos(relPos), relPos, helper.getTick());
        }
    }

    public static void spawnItemCentered(GameTestHelper helper, Item item, BlockPos relPos)
    {
        helper.spawnItem(item, relPos.getX() + .5F, relPos.getY(), relPos.getZ() + .5F);
    }

    // == Occlusion testing ==

    public static boolean assertCanOcclude(GameTestHelper helper, Block block)
    {
        if (!assertFramedBlock(helper, block))
        {
            return false;
        }

        if (!((IFramedBlock) block).getBlockType().canOccludeWithSolidCamo())
        {
            helper.fail(String.format("Block %s can not occlude with a solid camo", Registry.BLOCK.getKey(block)));
            return false;
        }
        return true;
    }

    /**
     * Test whether the given {@link BlockState} occludes the light source placed below the block
     */
    public static void testBlockOccludesLightBelow(GameTestHelper helper, BlockState state)
    {
        testBlockOccludesLight(helper, OCCLUSION_BLOCK_TOP_BOTTOM, OCCLUSION_LIGHT_TOP, state, List.of(Direction.UP));
    }

    /**
     * Test whether the given {@link BlockState} occludes the light source placed above the block
     */
    public static void testBlockOccludesLightAbove(GameTestHelper helper, BlockState state)
    {
        testBlockOccludesLight(helper, OCCLUSION_BLOCK_TOP_BOTTOM, OCCLUSION_LIGHT_BOTTOM, state, List.of(Direction.DOWN));
    }

    /**
     * Test whether the given {@link BlockState} occludes the light source placed on the north side of the block
     */
    public static void testBlockOccludesLightNorth(GameTestHelper helper, BlockState state)
    {
        testBlockOccludesLight(helper, OCCLUSION_BLOCK_SIDE, OCCLUSION_LIGHT_SIDE, state, List.of(Direction.SOUTH));
    }

    /**
     * Test whether the given double block {@link BlockState} occludes the light source placed below the block
     */
    public static void testDoubleBlockOccludesLightBelow(GameTestHelper helper, BlockState state, List<Direction> camoSides)
    {
        testBlockOccludesLight(helper, OCCLUSION_BLOCK_TOP_BOTTOM, OCCLUSION_LIGHT_TOP, state, camoSides);
    }

    /**
     * Test whether the given double block {@link BlockState} occludes the light source placed above the block
     */
    public static void testDoubleBlockOccludesLightAbove(GameTestHelper helper, BlockState state, List<Direction> camoSides)
    {
        testBlockOccludesLight(helper, OCCLUSION_BLOCK_TOP_BOTTOM, OCCLUSION_LIGHT_BOTTOM, state, camoSides);
    }

    /**
     * Test whether the given {@link BlockState} occludes the light source placed on the north side of the block
     */
    public static void testDoubleBlockOccludesLightNorth(GameTestHelper helper, BlockState state, List<Direction> camoSides)
    {
        testBlockOccludesLight(helper, OCCLUSION_BLOCK_SIDE, OCCLUSION_LIGHT_SIDE, state, camoSides);
    }

    private static void testBlockOccludesLight(
            GameTestHelper helper, BlockPos blockPos, BlockPos lightPos, BlockState state, List<Direction> camoSides
    )
    {
        if (!assertCanOcclude(helper, state.getBlock()))
        {
            return;
        }

        //Indirectly validate that the correct structure is used
        helper.assertBlockPresent(Blocks.AIR, blockPos);
        helper.assertBlockPresent(Blocks.GLASS, lightPos);

        chainTasks(helper, List.of(
                () -> helper.setBlock(blockPos, state),
                () ->
                {
                    helper.assertBlockProperty(blockPos, FramedProperties.SOLID, false);
                    assertBlockLight(helper, blockPos, lightPos, 13);
                },
                () -> applyCamo(helper, blockPos, Blocks.GLASS, camoSides),
                () ->
                {
                    helper.assertBlockProperty(blockPos, FramedProperties.SOLID, false);
                    assertBlockLight(helper, blockPos, lightPos, 13);
                },
                () -> applyCamo(helper, blockPos, Blocks.AIR, camoSides),
                () -> applyCamo(helper, blockPos, Blocks.GRANITE, camoSides),
                () ->
                {
                    helper.assertBlockProperty(blockPos, FramedProperties.SOLID, true);
                    assertBlockLight(helper, blockPos, lightPos, 0);
                },
                helper::succeed
        ));
    }

    // == Light emission testing ==

    public static void testBlockLightEmission(GameTestHelper helper, BlockState state, List<Direction> camoSides)
    {
        testBlockLightEmission(helper, state, camoSides, 0);
    }

    public static void testBlockLightEmission(
            GameTestHelper helper, BlockState state, List<Direction> camoSides, int baseEmission
    )
    {
        //noinspection deprecation
        int glowstoneLight = Blocks.GLOWSTONE.defaultBlockState().getLightEmission();

        chainTasks(helper, List.of(
                () -> helper.setBlock(EMISSION_BLOCK, state),
                () -> assertBlockLightEmission(helper, EMISSION_BLOCK, EMISSION_LIGHT, baseEmission), //Check base emission
                () -> applyCamo(helper, EMISSION_BLOCK, Blocks.GLOWSTONE, camoSides),
                () -> assertBlockLightEmission(helper, EMISSION_BLOCK, EMISSION_LIGHT, glowstoneLight), //Check camo emission
                () -> applyCamo(helper, EMISSION_BLOCK, Blocks.AIR, camoSides),
                () -> assertBlockLightEmission(helper, EMISSION_BLOCK, EMISSION_LIGHT, baseEmission), //Check camo emission reset
                () -> clickWithItem(helper, EMISSION_BLOCK, Items.GLOWSTONE_DUST),
                () -> assertBlockLightEmission(helper, EMISSION_BLOCK, EMISSION_LIGHT, 15), //Check glowstone dust emission without camo
                () -> applyCamo(helper, EMISSION_BLOCK, Blocks.GLASS, camoSides),
                () -> assertBlockLightEmission(helper, EMISSION_BLOCK, EMISSION_LIGHT, 15), //Check glowstone dust emission with non-solid camo
                () -> applyCamo(helper, EMISSION_BLOCK, Blocks.AIR, camoSides),
                () -> assertBlockLightEmission(helper, EMISSION_BLOCK, EMISSION_LIGHT, 15), //Check glowstone dust emission after non-solid camo removed
                () -> applyCamo(helper, EMISSION_BLOCK, Blocks.GRANITE, camoSides),
                () -> assertBlockLightEmission(helper, EMISSION_BLOCK, EMISSION_LIGHT, 15), //Check glowstone dust emission with solid camo
                () -> applyCamo(helper, EMISSION_BLOCK, Blocks.AIR, camoSides),
                () -> assertBlockLightEmission(helper, EMISSION_BLOCK, EMISSION_LIGHT, 15), //Check glowstone dust emission after solid camo removed
                helper::succeed
        ));
    }

    public static void assertBlockLightEmission(GameTestHelper helper, BlockPos blockPos, BlockPos lightPos, int light)
    {
        BlockPos absPos = helper.absolutePos(blockPos);
        int emission = AuxLight.getEmission(helper.getLevel().getBlockState(absPos), helper.getLevel(), absPos);
        if (emission != light)
        {
            BlockState state = helper.getBlockState(blockPos);
            throw new GameTestAssertPosException(
                    String.format("Incorrect light emission for %s, expected %d, got %d", state, light, emission),
                    helper.absolutePos(lightPos),
                    lightPos,
                    helper.getTick()
            );
        }

        assertBlockLight(helper, blockPos, lightPos, Math.max(light - 1, 0));
    }

    private static void assertBlockLight(GameTestHelper helper, BlockPos blockPos, BlockPos lightPos, int light)
    {
        awaitLight(helper, () -> assertBlockLightNow(helper, blockPos, lightPos, light));
    }

    /**
     * Waits for the light engine to settle on the expected value by repeating the given check until it passes.
     * <p>
     * The light engine processes updates on worker threads while the game test server ticks without pausing, a fixed
     * delay in ticks therefore doesn't guarantee that a light change was applied by the time the light level is checked.
     * The wait blocks the server thread (and therefore doesn't use up game test ticks) for at most
     * {@value #LIGHT_TIMEOUT_SECONDS} seconds, the last failure is rethrown if the expected value never shows up.
     * The light engine has to be kicked manually because queued light tasks are only processed once an update is
     * scheduled, which is otherwise done by the server thread when ticking the chunk source
     */
    private static void awaitLight(GameTestHelper helper, Runnable check)
    {
        ThreadedLevelLightEngine lightEngine = helper.getLevel().getChunkSource().getLightEngine();
        long start = System.nanoTime();
        while (true)
        {
            try
            {
                check.run();
                return;
            }
            catch (GameTestAssertException e)
            {
                if (System.nanoTime() - start > LIGHT_TIMEOUT_NANOS)
                {
                    throw e;
                }
            }
            lightEngine.tryScheduleUpdate();
            LockSupport.parkNanos(LIGHT_POLL_INTERVAL_NANOS);
        }
    }

    private static void assertBlockLightNow(GameTestHelper helper, BlockPos blockPos, BlockPos lightPos, int light)
    {
        int actualLight = helper.getLevel().getLightEngine().getRawBrightness(helper.absolutePos(lightPos), 15);
        if (actualLight != light)
        {
            BlockState state = helper.getBlockState(blockPos);
            throw new GameTestAssertPosException(
                    String.format("Incorrect light level for %s, expected %d, got %d", state, light, actualLight),
                    helper.absolutePos(lightPos),
                    lightPos,
                    helper.getTick()
            );
        }
    }

    // == Intangibility testing ==

    public static void testBlockIntangibility(GameTestHelper helper, BlockState state)
    {
        if (!FramedBlocksAPI.getInstance().enableIntangibility())
        {
            helper.fail("Intangibility is not enabled in the ServerConfig");
        }

        chainTasks(helper, List.of(
                () -> helper.setBlock(INTANGIBILITY_BLOCK, state),
                () ->
                {
                    FramedBlockEntity be = getBlockEntity(helper, INTANGIBILITY_BLOCK, FramedBlockEntity.class);
                    assertTrue(
                            helper,
                            INTANGIBILITY_BLOCK,
                            !be.isIntangible(CollisionContext.empty()),
                            () -> String.format("Block '%s' is intangible without interaction", state.getBlock())
                    );

                    BlockPos pos = helper.absolutePos(INTANGIBILITY_BLOCK);
                    BlockState currState = helper.getBlockState(INTANGIBILITY_BLOCK);
                    assertTrue(
                            helper,
                            INTANGIBILITY_BLOCK,
                            !currState.getShape(helper.getLevel(), pos, CollisionContext.empty()).isEmpty(),
                            () -> String.format("Block '%s' returns an empty shape when not intangible", state.getBlock())
                    );
                },
                () -> clickWithItem(helper, INTANGIBILITY_BLOCK, FramedBlocksAPI.getInstance().getIntangibilityMarkerItem()),
                () ->
                {
                    FramedBlockEntity be = getBlockEntity(helper, INTANGIBILITY_BLOCK, FramedBlockEntity.class);
                    assertTrue(
                            helper,
                            INTANGIBILITY_BLOCK,
                            be.isIntangible(CollisionContext.empty()),
                            () -> String.format("Block '%s' is not intangible after interaction", state.getBlock())
                    );

                    BlockPos pos = helper.absolutePos(INTANGIBILITY_BLOCK);
                    BlockState currState = helper.getBlockState(INTANGIBILITY_BLOCK);
                    assertTrue(
                            helper,
                            INTANGIBILITY_BLOCK,
                            currState.getShape(helper.getLevel(), pos, CollisionContext.empty()).isEmpty(),
                            () -> String.format("Block '%s' does not return an empty shape when intangible", state.getBlock())
                    );

                    Player player = helper.makeMockPlayer();
                    CollisionContext ctx = CollisionContext.of(player);
                    Registry.ITEM.getTag(Utils.DISABLE_INTANGIBLE)
                            .stream()
                            .flatMap(HolderSet::stream)
                            .map(Holder::value)
                            .forEach(item ->
                            {
                                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));

                                assertTrue(
                                        helper,
                                        INTANGIBILITY_BLOCK,
                                        !be.isIntangible(ctx),
                                        () -> String.format(
                                                "Block '%s' is intangible when targetted by item '%s' which is tagged with 'framedblocks_fabric:disable_intangible'",
                                                state.getBlock(),
                                                item
                                        )
                                );

                                assertTrue(
                                        helper,
                                        INTANGIBILITY_BLOCK,
                                        !currState.getShape(helper.getLevel(), pos, ctx).isEmpty(),
                                        () -> String.format(
                                                "Block '%s' is intangible when targetted by item '%s' which is tagged with 'framedblocks_fabric:disable_intangible'",
                                                state.getBlock(),
                                                item
                                        )
                                );
                            });

                    if (Platform.isClient())
                    {
                        ClientGuard.testHasParticleOverride(helper, state);
                    }
                    else
                    {
                        LOGGER.warn("Can't test particle override of block '{}', running on dedicated server", state.getBlock());
                    }
                },
                () -> clickWithItem(helper, INTANGIBILITY_BLOCK, Utils.FRAMED_SCREWDRIVER.get(), true),
                () ->
                {
                    FramedBlockEntity be = getBlockEntity(helper, INTANGIBILITY_BLOCK, FramedBlockEntity.class);
                    assertTrue(
                            helper,
                            INTANGIBILITY_BLOCK,
                            !be.isIntangible(CollisionContext.empty()),
                            () -> String.format("Block '%s' is intangible after removing marker", state.getBlock())
                    );

                    BlockPos pos = helper.absolutePos(INTANGIBILITY_BLOCK);
                    BlockState currState = helper.getBlockState(INTANGIBILITY_BLOCK);
                    assertTrue(
                            helper,
                            INTANGIBILITY_BLOCK,
                            !currState.getShape(helper.getLevel(), pos, CollisionContext.empty()).isEmpty(),
                            () -> String.format("Block '%s' does returns an empty shape after removing marker", state.getBlock())
                    );
                },
                helper::succeed
        ));
    }

    private static final class ClientGuard
    {
        public static void testHasParticleOverride(GameTestHelper helper, BlockState state)
        {
            IClientBlockEffects blockExt = ClientBlockEffects.of(state);
            assertTrue(
                    helper,
                    INTANGIBILITY_BLOCK,
                    blockExt instanceof FramedBlockRenderProperties,
                    () -> String.format("Block '%s' doesn't have required client block effects", state.getBlock())
            );

            BlockPos pos = helper.absolutePos(INTANGIBILITY_BLOCK);
            BlockHitResult miss = BlockHitResult.miss(Vec3.ZERO, Direction.UP, pos);
            boolean hit = false;
            boolean destroy = false;

            try
            {
                ParticleEngine engine = Minecraft.getInstance().particleEngine;
                hit = blockExt.addHitEffects(state, helper.getLevel(), miss, engine);
                destroy = blockExt.addDestroyEffects(state, helper.getLevel(), pos, engine);
            }
            catch (Throwable e)
            {
                helper.fail(String.format("Error while testing particle overrides, likely caused by a misconfigured particle override:\n%s", e));
            }

            assertTrue(helper, INTANGIBILITY_BLOCK, hit, () -> String.format("Block '%s' doesn't handle hit particles", state.getBlock()));
            assertTrue(helper, INTANGIBILITY_BLOCK, destroy, () -> String.format("Block '%s' doesn't handle destroy particles", state.getBlock()));
        }
    }

    // == Beacon beam tint testing ==

    public static void testBeaconBeamTinting(GameTestHelper helper, BlockState state, List<Direction> camoSides)
    {
        chainTasks(helper, List.of(
                () -> helper.setBlock(BEACON_TINT_BLOCK, state),
                () -> assertBeaconTint(helper, Blocks.AIR, Objects::isNull, "null"),
                () -> applyCamo(helper, BEACON_TINT_BLOCK, Blocks.RED_STAINED_GLASS, camoSides),
                () -> assertBeaconTint(helper, Blocks.RED_STAINED_GLASS, BEACON_PREDICATE_RED, BEACON_COLOR_TEXT_RED),
                helper::succeed
        ));
    }

    private static void assertBeaconTint(GameTestHelper helper, Block camo, Predicate<float[]> predicate, String expected)
    {
        BlockState state = helper.getBlockState(BEACON_TINT_BLOCK);
        assertFramedBlock(helper, state.getBlock());

        float[] tint = BlockHooks.getBeaconColorMultiplier(
                state,
                helper.getLevel(),
                helper.absolutePos(BEACON_TINT_BLOCK),
                helper.absolutePos(BEACON_TINT_BEACON)
        );
        assertTrue(helper, BEACON_TINT_BLOCK, predicate.test(tint), () -> String.format(
                "Block '%s' applies incorrect beacon color multiplier for camo '%s', expected %s, got %s",
                state.getBlock(), camo, expected, Arrays.toString(tint)
        ));
    }



    private TestUtils() { }

    private static Vec3 findHit(
            xfacthd.framedblocks.common.blockentity.FramedDoubleBlockEntity be, BlockPos pos, Direction side, boolean secondary, Vec3 fallback
    )
    {
        for (int i = 0; i < 1000; i++)
        {
            Vec3 vec = Vec3.atLowerCornerOf(pos).add((i % 10 + .5) / 10, (i / 10 % 10 + .5) / 10, (i / 100 + .5) / 10);
            if (be.debugHitSecondary(new BlockHitResult(vec, side, pos, true)) == secondary)
            {
                return vec;
            }
        }
        return fallback;
    }
}
