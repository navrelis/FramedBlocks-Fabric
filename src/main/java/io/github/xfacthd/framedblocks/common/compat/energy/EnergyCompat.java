package io.github.xfacthd.framedblocks.common.compat.energy;

import io.github.xfacthd.framedblocks.platform.Platform;
import io.github.xfacthd.framedblocks.platform.transfer.RegisterCapabilitiesEvent;

/**
 * Exposes the energy buffer of the Powered Framing Saw to external energy APIs.
 * <p>
 * Fabric has no common energy API in the API itself, the mod therefore has no hard energy dependency: the saw keeps an
 * internal energy buffer ({@code PoweredFramingSawBlockEntity#getEnergyStorage()}) and, as long as the server config
 * value {@code poweredSawRequiresEnergy} is false, works without consuming any energy.
 * <p>
 * If Team Reborn Energy is installed, the block entity registrations of the energy capability are bound to its sided
 * block lookup, see {@link RebornEnergyCompat}. The saw only consumes energy, extraction is never supported
 */
public final class EnergyCompat
{
    private static final String REBORN_ENERGY_MOD_ID = "team_reborn_energy";

    /**
     * Called once by {@code TransferSetup} after the capability registrations were collected
     */
    public static void init(RegisterCapabilitiesEvent event)
    {
        if (Platform.isModLoaded(REBORN_ENERGY_MOD_ID))
        {
            RebornEnergyCompat.init(event);
        }
    }

    private EnergyCompat() { }
}
