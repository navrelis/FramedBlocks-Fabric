package xfacthd.framedblocks.platform.net;

import net.minecraft.network.FriendlyByteBuf;

/**
 * Stand-in for Fabric API's {@code FabricPacket}, which Fabric API for Minecraft 1.19.3 does not have
 */
public interface FabricPacket
{
    void write(FriendlyByteBuf buf);

    PacketType<?> getType();
}
