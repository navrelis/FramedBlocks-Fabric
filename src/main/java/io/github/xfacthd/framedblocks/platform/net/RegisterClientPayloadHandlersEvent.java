package io.github.xfacthd.framedblocks.platform.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Stand-in for NeoForge's {@code RegisterClientPayloadHandlersEvent}, dispatched through
 * {@link io.github.xfacthd.framedblocks.platform.event.ModEvents} by {@link NetworkSetup}. Client only
 * <p>
 * Owner: N-C2
 */
public final class RegisterClientPayloadHandlersEvent
{
    public <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, IPayloadHandler<T> handler)
    {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, ctx) ->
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
                    if (ctx.client().isSameThread()) task.run(); else ctx.client().execute(task);
                }
            };
            handler.handle(payload, context);
        });
    }
}
