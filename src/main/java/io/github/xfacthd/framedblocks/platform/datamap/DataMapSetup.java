package io.github.xfacthd.framedblocks.platform.datamap;

import io.github.xfacthd.framedblocks.platform.event.ModEvents;

/**
 * Entry point of the data map lane, called from {@code FramedBlocks#onInitialize()}
 * <p>
 * Owner: N-C2
 */
public final class DataMapSetup
{
    public static void init()
    {
        // TODO N-C2: reload listener, sync payload, fire DataMapsUpdatedEvent on both sides
        ModEvents.post(new RegisterDataMapTypesEvent());
    }

    private DataMapSetup() { }
}
