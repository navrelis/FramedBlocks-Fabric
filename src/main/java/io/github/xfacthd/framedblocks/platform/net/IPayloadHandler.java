package io.github.xfacthd.framedblocks.platform.net;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Stand-in for NeoForge's {@code IPayloadHandler}
 * <p>
 * Owner: N-C2
 */
@FunctionalInterface
public interface IPayloadHandler<T extends CustomPacketPayload>
{
    void handle(T payload, IPayloadContext context);
}
