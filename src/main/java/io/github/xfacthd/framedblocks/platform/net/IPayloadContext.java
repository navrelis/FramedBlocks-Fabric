package io.github.xfacthd.framedblocks.platform.net;

import net.minecraft.world.entity.player.Player;

/**
 * Stand-in for NeoForge's {@code IPayloadContext}. Handlers are always invoked on the main thread of the receiving side
 * <p>
 * Owner: N-C2
 */
public interface IPayloadContext
{
    /**
     * {@return the player which received (clientbound) or sent (serverbound) the payload}
     */
    Player player();

    /**
     * Runs the given task on the main thread, immediately if already called from there
     */
    void enqueueWork(Runnable task);
}
