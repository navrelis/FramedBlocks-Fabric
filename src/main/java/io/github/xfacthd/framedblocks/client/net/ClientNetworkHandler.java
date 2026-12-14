package io.github.xfacthd.framedblocks.client.net;

import io.github.xfacthd.framedblocks.client.screen.FramedSignScreen;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedSignBlockEntity;
import io.github.xfacthd.framedblocks.common.data.cullupdate.ClientCullingUpdateTracker;
import io.github.xfacthd.framedblocks.common.net.payload.clientbound.ClientboundCullingUpdatePayload;
import io.github.xfacthd.framedblocks.common.net.payload.clientbound.ClientboundOpenSignScreenPayload;
import io.github.xfacthd.framedblocks.platform.net.IPayloadContext;
import io.github.xfacthd.framedblocks.platform.net.RegisterClientPayloadHandlersEvent;
import net.minecraft.client.Minecraft;

public final class ClientNetworkHandler
{
    public static void onRegisterPayloadHandlers(RegisterClientPayloadHandlersEvent event)
    {
        event.register(ClientboundOpenSignScreenPayload.TYPE, ClientNetworkHandler::handleOpenSignScreen);
        event.register(ClientboundCullingUpdatePayload.TYPE, ClientNetworkHandler::handleCullingUpdate);
    }

    private static void handleOpenSignScreen(ClientboundOpenSignScreenPayload payload, IPayloadContext ctx)
    {
        //noinspection ConstantConditions
        if (Minecraft.getInstance().level.getBlockEntity(payload.pos()) instanceof FramedSignBlockEntity be)
        {
            Minecraft.getInstance().setScreen(new FramedSignScreen(be, payload.frontText()));
        }
    }

    private static void handleCullingUpdate(ClientboundCullingUpdatePayload payload, IPayloadContext ctx)
    {
        ClientCullingUpdateTracker.handleCullingUpdates(payload.chunk(), payload.positions());
    }

    private ClientNetworkHandler() { }
}
