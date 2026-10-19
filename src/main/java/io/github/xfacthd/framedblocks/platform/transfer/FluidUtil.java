package io.github.xfacthd.framedblocks.platform.transfer;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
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
     * Tries to fill the handler from or drain it into the fluid container the player holds in the given hand. Runs
     * Fabric's {@link FluidStorageUtil#interactWithFluidStorage}, which moves fluid in a single transaction (the
     * handler is changed and notifies exactly once, or not at all), plays the matching sound and leaves the held stack
     * of a creative player untouched. The held container is resolved through {@code FluidStorage.ITEM}, which includes
     * the container items of this mod. The position is only informational, Fabric plays the sound at the player
     * @return true if fluid was transferred
     */
    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, BlockPos pos, ResourceHandler<FluidResource> handler)
    {
        Storage<FluidVariant> storage = FluidResourceHandlerStorage.of(handler);
        if (storage == null)
        {
            return false;
        }
        return FluidStorageUtil.interactWithFluidStorage(storage, player, hand);
    }

    private FluidUtil() { }
}
