package io.github.xfacthd.framedblocks.platform.transfer;

import io.github.xfacthd.framedblocks.platform.event.ModEvents;

/**
 * Entry point of the transfer lane, called from {@code FramedBlocks#onInitialize()}
 * <p>
 * Owner: N-C3
 */
public final class TransferSetup
{
    public static void init()
    {
        // TODO N-C3: bind the collected registrations to the Fabric lookups (ItemStorage.SIDED, FluidStorage.SIDED/ITEM, EnergyStorage.SIDED)
        ModEvents.post(new RegisterCapabilitiesEvent());
    }

    private TransferSetup() { }
}
