package xfacthd.framedblocks.common.net;

import xfacthd.framedblocks.platform.net.FabricPacket;
import xfacthd.framedblocks.platform.net.PacketType;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class NetworkHandler
{
    /**
     * Registers the server-side packet receivers.
     * The client-side receivers are registered by {@link xfacthd.framedblocks.client.net.ClientNetworkHandler}.
     * Packets are decoded on the network thread and handled on the main thread
     */
    public static void init()
    {
        register(SignUpdatePacket.TYPE, SignUpdatePacket::handle);
        register(SelectFramingSawRecipePacket.TYPE, SelectFramingSawRecipePacket::handle);
    }

    public static FriendlyByteBuf encode(FabricPacket packet)
    {
        FriendlyByteBuf buf = PacketByteBufs.create();
        packet.write(buf);
        return buf;
    }

    public static void sendToPlayer(ServerPlayer player, FabricPacket packet)
    {
        ServerPlayNetworking.send(player, packet.getType().id(), encode(packet));
    }

    public static void sendToLevel(ServerLevel level, FabricPacket packet)
    {
        for (ServerPlayer player : PlayerLookup.world(level))
        {
            sendToPlayer(player, packet);
        }
    }



    private static <P extends FabricPacket> void register(PacketType<P> type, Handler<P> handler)
    {
        ServerPlayNetworking.registerGlobalReceiver(type.id(), (server, player, listener, buf, sender) ->
        {
            P packet = type.decoder().apply(buf);
            server.execute(() -> handler.handle(packet, player, sender));
        });
    }

    private interface Handler<P>
    {
        void handle(P packet, ServerPlayer player, PacketSender sender);
    }



    private NetworkHandler() { }
}
