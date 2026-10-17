package io.github.xfacthd.framedblocks.common.net;

import io.github.xfacthd.framedblocks.common.net.payload.clientbound.ClientboundCullingUpdatePayload;
import io.github.xfacthd.framedblocks.common.net.payload.clientbound.ClientboundOpenSignScreenPayload;
import io.github.xfacthd.framedblocks.common.net.payload.serverbound.ServerboundSelectFramingSawRecipePayload;
import io.github.xfacthd.framedblocks.platform.net.HandlerThread;
import io.github.xfacthd.framedblocks.platform.net.PayloadRegistrar;
import io.github.xfacthd.framedblocks.platform.net.RegisterPayloadHandlersEvent;

public final class NetworkHandler
{
    private static final String PROTOCOL_VERSION = "3";

    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event)
    {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.executesOn(HandlerThread.MAIN)
                .playToClient(
                        ClientboundOpenSignScreenPayload.TYPE,
                        ClientboundOpenSignScreenPayload.CODEC
                )
                .playToClient(
                        ClientboundCullingUpdatePayload.TYPE,
                        ClientboundCullingUpdatePayload.CODEC
                )
                .playToServer(
                        ServerboundSelectFramingSawRecipePayload.TYPE,
                        ServerboundSelectFramingSawRecipePayload.CODEC,
                        ServerboundSelectFramingSawRecipePayload::handle
                );
    }



    private NetworkHandler() { }
}
