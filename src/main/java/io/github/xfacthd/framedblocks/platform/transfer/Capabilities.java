package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Stand-in for the NeoForge capability keys used by FramedBlocks
 * <p>
 * Owner: N-C3
 */
public final class Capabilities
{
    public static final class Item
    {
        public static final BlockCapability<ResourceHandler<ItemResource>, @Nullable Direction> BLOCK = BlockCapability.create(Identifier.withDefaultNamespace("item_handler"));

        private Item() { }
    }

    public static final class Fluid
    {
        public static final BlockCapability<ResourceHandler<FluidResource>, @Nullable Direction> BLOCK = BlockCapability.create(Identifier.withDefaultNamespace("fluid_handler"));
        @SuppressWarnings("unchecked")
        public static final ItemCapability<ResourceHandler<FluidResource>, ItemAccess> ITEM = ItemCapability.create(
                Identifier.withDefaultNamespace("fluid_handler"), (Class<ResourceHandler<FluidResource>>) (Class<?>) ResourceHandler.class, ItemAccess.class
        );

        private Fluid() { }
    }

    public static final class Energy
    {
        public static final BlockCapability<EnergyHandler, @Nullable Direction> BLOCK = BlockCapability.create(Identifier.withDefaultNamespace("energy_handler"));

        private Energy() { }
    }

    private Capabilities() { }
}
