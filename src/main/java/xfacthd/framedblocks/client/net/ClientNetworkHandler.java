package xfacthd.framedblocks.client.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import xfacthd.framedblocks.platform.net.FabricPacket;
import xfacthd.framedblocks.platform.net.PacketType;
import xfacthd.framedblocks.api.block.update.CullingUpdatePacket;
import xfacthd.framedblocks.client.util.ClientAccess;
import xfacthd.framedblocks.common.net.NetworkHandler;
import xfacthd.framedblocks.common.net.OpenSignScreenPacket;

import java.util.function.Consumer;

/**
 * Client-side packet receivers, must only be loaded on the physical client.
 * Packets are decoded on the network thread and handled on the client thread
 */
public final class ClientNetworkHandler
{
    public static void init()
    {
        register(OpenSignScreenPacket.TYPE, packet -> ClientAccess.openSignScreen(packet.pos(), packet.frontText()));
        register(CullingUpdatePacket.TYPE, CullingUpdatePacket::handle);
    }

    public static void sendToServer(FabricPacket packet)
    {
        ClientPlayNetworking.send(packet.getType().id(), NetworkHandler.encode(packet));
    }

    private static <P extends FabricPacket> void register(PacketType<P> type, Consumer<P> handler)
    {
        ClientPlayNetworking.registerGlobalReceiver(type.id(), (client, listener, buf, sender) ->
        {
            P packet = type.decoder().apply(buf);
            client.execute(() -> handler.accept(packet));
        });
    }



    private ClientNetworkHandler() { }
}
