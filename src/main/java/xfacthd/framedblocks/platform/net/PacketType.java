package xfacthd.framedblocks.platform.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/**
 * Stand-in for Fabric API's {@code PacketType}
 */
public record PacketType<P extends FabricPacket>(ResourceLocation id, Function<FriendlyByteBuf, P> decoder)
{
    public static <P extends FabricPacket> PacketType<P> create(ResourceLocation id, Function<FriendlyByteBuf, P> decoder)
    {
        return new PacketType<>(id, decoder);
    }
}
