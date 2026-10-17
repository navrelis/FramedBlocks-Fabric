package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/**
 * Stand-in for NeoForge's {@code FluidUtil}
 * <p>
 * Owner: N-C3
 */
public final class FluidUtil
{
    /**
     * Tries to fill the handler from or drain it into the fluid container the player holds in the given hand
     * @return true if fluid was transferred
     */
    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, BlockPos pos, ResourceHandler<FluidResource> handler)
    {
        // TODO N-C3
        return false;
    }

    private FluidUtil() { }
}
