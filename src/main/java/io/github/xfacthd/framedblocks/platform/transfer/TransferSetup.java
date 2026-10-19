package io.github.xfacthd.framedblocks.platform.transfer;

import io.github.xfacthd.framedblocks.common.compat.energy.EnergyCompat;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import io.github.xfacthd.framedblocks.platform.transfer.RegisterCapabilitiesEvent.ItemCapabilityProvider;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Entry point of the transfer lane, called from {@code FramedBlocks#onInitialize()} after the content registration.
 * Posts the {@link RegisterCapabilitiesEvent} and binds the collected registrations to the Fabric lookups:
 * <ul>
 *     <li>{@link Capabilities.Item#BLOCK} to {@code ItemStorage.SIDED} (through {@link ItemResourceHandlerStorage})</li>
 *     <li>{@link Capabilities.Fluid#BLOCK} to {@code FluidStorage.SIDED} (through {@link FluidResourceHandlerStorage})</li>
 *     <li>{@link Capabilities.Fluid#ITEM} to {@code FluidStorage.ITEM}, with the provider also kept for direct queries</li>
 *     <li>other item capabilities to the {@code ItemApiLookup} with the id of the capability</li>
 *     <li>{@link Capabilities.Energy#BLOCK} to Team Reborn Energy's {@code EnergyStorage.SIDED}, but only if that mod is loaded
 *     (see {@link EnergyCompat})</li>
 * </ul>
 * Lookups return nothing for block entities which were removed from the level
 * <p>
 * Owner: N-C3
 */
public final class TransferSetup
{
    private static final Map<Item, ItemCapabilityProvider<ResourceHandler<FluidResource>, ItemAccess>> FLUID_ITEM_PROVIDERS = new HashMap<>();

    public static void init()
    {
        RegisterCapabilitiesEvent event = ModEvents.post(new RegisterCapabilitiesEvent());

        for (RegisterCapabilitiesEvent.BlockEntityRegistration<?, ?, ?> registration : event.getBlockEntityRegistrations())
        {
            bindBlockEntity(registration);
        }
        for (RegisterCapabilitiesEvent.ItemRegistration<?, ?> registration : event.getItemRegistrations())
        {
            bindItem(registration);
        }
        EnergyCompat.init(event);
    }

    @Nullable
    static ItemCapabilityProvider<ResourceHandler<FluidResource>, ItemAccess> getFluidItemProvider(Item item)
    {
        return FLUID_ITEM_PROVIDERS.get(item);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void bindBlockEntity(RegisterCapabilitiesEvent.BlockEntityRegistration<?, ?, ?> registration)
    {
        BlockCapability<?, ?> capability = registration.capability();
        BlockEntityType type = registration.type();
        RegisterCapabilitiesEvent.BlockEntityCapabilityProvider provider = registration.provider();

        if (capability == Capabilities.Item.BLOCK)
        {
            ItemStorage.SIDED.registerForBlockEntity((BlockEntity be, @Nullable Direction side) ->
            {
                if (be.isRemoved())
                {
                    return null;
                }
                ResourceHandler<ItemResource> handler = (ResourceHandler<ItemResource>) provider.getCapability(be, side);
                return handler != null ? ItemResourceHandlerStorage.of(handler) : null;
            }, type);
        }
        else if (capability == Capabilities.Fluid.BLOCK)
        {
            FluidStorage.SIDED.registerForBlockEntity((BlockEntity be, @Nullable Direction side) ->
            {
                if (be.isRemoved())
                {
                    return null;
                }
                ResourceHandler<FluidResource> handler = (ResourceHandler<FluidResource>) provider.getCapability(be, side);
                return FluidResourceHandlerStorage.of(handler);
            }, type);
        }
        else if (capability != Capabilities.Energy.BLOCK)
        {
            // The energy lookup is bound by EnergyCompat, it only exists if Team Reborn Energy is installed
            throw new IllegalArgumentException("Unsupported block capability: " + capability);
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void bindItem(RegisterCapabilitiesEvent.ItemRegistration<?, ?> registration)
    {
        ItemCapability<?, ?> capability = registration.capability();
        RegisterCapabilitiesEvent.ItemCapabilityProvider provider = registration.provider();
        Item[] items = new Item[registration.items().length];
        for (int i = 0; i < items.length; i++)
        {
            ItemLike item = registration.items()[i];
            items[i] = item.asItem();
            if (items[i] == Items.AIR)
            {
                throw new IllegalStateException("Item capability registered for " + item + ", which has no item. Is the item registered yet?");
            }
        }

        if (capability == Capabilities.Fluid.ITEM)
        {
            for (Item item : items)
            {
                FLUID_ITEM_PROVIDERS.put(item, provider);
            }
            FluidStorage.ITEM.registerForItems((stack, context) ->
            {
                ResourceHandler<FluidResource> handler = (ResourceHandler<FluidResource>) provider.getCapability(stack, ItemAccess.of(context));
                Storage<FluidVariant> storage = FluidResourceHandlerStorage.of(handler);
                return storage;
            }, items);
        }
        else
        {
            net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup lookup = net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup.get(
                    capability.id(), capability.type(), capability.contextType()
            );
            lookup.registerForItems((stack, context) -> provider.getCapability(stack, context), items);
        }
    }

    private TransferSetup() { }
}
