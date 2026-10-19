package io.github.xfacthd.framedblocks.common.compat.energy;

import io.github.xfacthd.framedblocks.platform.transfer.Capabilities;
import io.github.xfacthd.framedblocks.platform.transfer.EnergyHandler;
import io.github.xfacthd.framedblocks.platform.transfer.RegisterCapabilitiesEvent;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/**
 * Must only be touched when Team Reborn Energy is loaded, see {@link EnergyCompat#init(RegisterCapabilitiesEvent)}
 */
final class RebornEnergyCompat
{
    static void init(RegisterCapabilitiesEvent event)
    {
        for (RegisterCapabilitiesEvent.BlockEntityRegistration<?, ?, ?> registration : event.getBlockEntityRegistrations())
        {
            if (registration.capability() == Capabilities.Energy.BLOCK)
            {
                register(registration);
            }
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void register(RegisterCapabilitiesEvent.BlockEntityRegistration<?, ?, ?> registration)
    {
        BlockEntityType type = registration.type();
        RegisterCapabilitiesEvent.BlockEntityCapabilityProvider provider = registration.provider();
        // The adapter is stateless (the handler owns the snapshots), a new one per lookup is fine
        EnergyStorage.SIDED.registerForBlockEntity((BlockEntity be, @Nullable Direction side) ->
        {
            if (be.isRemoved())
            {
                return null;
            }
            EnergyHandler handler = (EnergyHandler) provider.getCapability(be, side);
            return handler != null ? new RebornEnergyStorage(handler) : null;
        }, type);
    }

    private RebornEnergyCompat() { }
}
