package io.github.xfacthd.framedblocks.platform.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Stand-in for NeoForge's {@code ClientPacketDistributor}. Client only
 * <p>
 * Owner: N-C2
 */
public final class ClientPacketDistributor
{
    public static void sendToServer(CustomPacketPayload payload)
    {
        ClientPlayNetworking.send(payload);
    }

    private ClientPacketDistributor() { }
}
