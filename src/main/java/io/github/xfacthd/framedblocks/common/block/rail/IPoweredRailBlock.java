package io.github.xfacthd.framedblocks.common.block.rail;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Implemented by the framed rails which conduct redstone power like a powered or activator rail.
 * <p>
 * NeoForge's {@code PoweredRailBlock} has an {@code isPoweredRail} constructor argument and an {@code isActivatorRail()}
 * method which the framed rails use to tell the two apart. Vanilla distinguishes the two by block identity
 * ({@link Blocks#POWERED_RAIL}, {@link Blocks#ACTIVATOR_RAIL}), the mixins into the rail and minecart code therefore
 * use {@link #getRailKind(Block)} wherever vanilla compares the block with one of the two
 */
public interface IPoweredRailBlock
{
    int KIND_NONE = 0;
    int KIND_POWERED = 1;
    int KIND_ACTIVATOR = 2;

    /**
     * {@return true if this rail behaves like a powered rail, false if it behaves like an activator rail}
     */
    boolean isPoweredRail();

    /**
     * {@return the kind of powered rail the given block behaves like, either {@link #KIND_POWERED},
     * {@link #KIND_ACTIVATOR} or {@link #KIND_NONE}}
     */
    static int getRailKind(Block block)
    {
        if (block == Blocks.POWERED_RAIL)
        {
            return KIND_POWERED;
        }
        if (block == Blocks.ACTIVATOR_RAIL)
        {
            return KIND_ACTIVATOR;
        }
        if (block instanceof IPoweredRailBlock rail)
        {
            return rail.isPoweredRail() ? KIND_POWERED : KIND_ACTIVATOR;
        }
        return KIND_NONE;
    }

    /**
     * {@return true if the given state is of the same kind of powered rail as the given vanilla rail block, which
     * is either {@link Blocks#POWERED_RAIL} or {@link Blocks#ACTIVATOR_RAIL}}
     */
    static boolean isSameKind(BlockState state, Block vanillaRail)
    {
        int kind = getRailKind(vanillaRail);
        return kind != KIND_NONE && kind == getRailKind(state.getBlock());
    }

    /**
     * Used by the minecart mixins in place of vanilla's {@code state.is(Blocks.POWERED_RAIL)} and
     * {@code state.is(Blocks.ACTIVATOR_RAIL)}: NeoForge replaced these with checks for the rail kind
     *
     * @param state the state of the rail the minecart is on
     * @param vanillaBlock the vanilla block of the kind of rail vanilla checks for
     * @return true if the state is a framed rail of the same kind as the given vanilla block
     */
    static boolean isFramedRailOfKind(BlockState state, Block vanillaBlock)
    {
        int kind = getRailKind(vanillaBlock);
        return kind != KIND_NONE && state.getBlock() instanceof IPoweredRailBlock && getRailKind(state.getBlock()) == kind;
    }
}
