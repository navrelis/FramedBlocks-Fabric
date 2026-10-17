package io.github.xfacthd.framedblocks.platform.net;

import io.github.xfacthd.framedblocks.platform.event.ModEvents;

/**
 * Entry point of the networking lane. {@link #init()} is called from {@code FramedBlocks#onInitialize()},
 * {@link #initClient()} from {@code FBClient#onInitializeClient()}
 * <p>
 * Owner: N-C2
 */
public final class NetworkSetup
{
    public static void init()
    {
        ModEvents.post(new RegisterPayloadHandlersEvent());
    }

    public static void initClient()
    {
        ModEvents.post(new RegisterClientPayloadHandlersEvent());
    }

    private NetworkSetup() { }
}
