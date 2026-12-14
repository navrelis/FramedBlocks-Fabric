package io.github.xfacthd.framedblocks.platform.net;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;

/**
 * Stand-in for NeoForge's {@code PayloadRegistrar}, registers payload types and server-side handlers through Fabric's networking API
 * <p>
 * Owner: N-C2
 */
public final class PayloadRegistrar
{
    PayloadRegistrar() { }

    public PayloadRegistrar executesOn(HandlerThread thread)
    {
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(
            CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec
    )
    {
        PayloadTypeRegistry.clientboundPlay().register(type, codec);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(
            CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler
    )
    {
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, ctx) ->
        {
            IPayloadContext context = new IPayloadContext()
            {
                @Override
                public net.minecraft.world.entity.player.Player player()
                {
                    return ctx.player();
                }

                @Override
                public void enqueueWork(Runnable task)
                {
                    if (ctx.server().isSameThread()) task.run(); else ctx.server().execute(task);
                }
            };
            handler.handle(payload, context);
        });
        return this;
    }
}
