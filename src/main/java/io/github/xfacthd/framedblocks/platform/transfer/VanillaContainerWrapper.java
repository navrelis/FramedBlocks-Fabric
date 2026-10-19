package io.github.xfacthd.framedblocks.platform.transfer;

import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * Stand-in for NeoForge's {@code VanillaContainerWrapper}: exposes a vanilla {@link Container} as a {@link ResourceHandler}.
 * The wrapper is a thin view over Fabric's {@link InventoryStorage}, which owns the (single, per container slot)
 * snapshot participants; the wrapper itself is stateless. Fabric's own special handling of vanilla containers
 * (hoppers, chiseled bookshelves, furnaces, ...) therefore applies. When a wrapper is exposed to the Fabric Transfer API
 * again, {@link #storage()} is returned instead of wrapping the wrapper
 * <p>
 * Owner: N-C3
 */
public final class VanillaContainerWrapper implements ResourceHandler<ItemResource>
{
    private final Container container;
    private final @Nullable WorldlyContainer sidedContainer;
    private final @Nullable Direction side;
    private final SlottedStorage<ItemVariant> storage;

    private VanillaContainerWrapper(Container container, @Nullable Direction side)
    {
        this.container = container;
        this.sidedContainer = side != null && container instanceof WorldlyContainer worldly ? worldly : null;
        this.side = this.sidedContainer != null ? side : null;
        this.storage = InventoryStorage.of(container, side);
    }

    public static VanillaContainerWrapper of(Container container)
    {
        return new VanillaContainerWrapper(container, null);
    }

    /**
     * {@return a wrapper for the given side}. For a {@link WorldlyContainer} and a non-null side Fabric exposes only the
     * slots of that side ({@link WorldlyContainer#getSlotsForFace}), numbered from zero, so the handler index is mapped to
     * the container slot where the container itself is addressed. For plain containers the side has no effect
     */
    public static VanillaContainerWrapper of(Container container, @Nullable Direction side)
    {
        return new VanillaContainerWrapper(container, side);
    }

    /**
     * {@return the Fabric storage backing this wrapper}
     */
    public SlottedStorage<ItemVariant> storage()
    {
        return storage;
    }

    private int containerSlot(int index)
    {
        if (sidedContainer != null && side != null)
        {
            int[] slots = sidedContainer.getSlotsForFace(side);
            return slots[Objects.checkIndex(index, slots.length)];
        }
        return index;
    }

    private SingleSlotStorage<ItemVariant> slot(int index)
    {
        return storage.getSlot(index);
    }

    @Override
    public int size()
    {
        return storage.getSlotCount();
    }

    @Override
    public ItemResource getResource(int index)
    {
        return ItemResource.of(slot(index).getResource());
    }

    @Override
    public long getAmountAsLong(int index)
    {
        return slot(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource)
    {
        return Math.min(container.getMaxStackSize(), resource.isEmpty() ? 64 : resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(int index, ItemResource resource)
    {
        return container.canPlaceItem(containerSlot(index), resource.toStack());
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction)
    {
        if (amount <= 0 || resource.isEmpty())
        {
            return 0;
        }
        return (int) slot(index).insert(resource.toVariant(), amount, transaction.fabric());
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction)
    {
        if (amount <= 0 || resource.isEmpty())
        {
            return 0;
        }
        return (int) slot(index).extract(resource.toVariant(), amount, transaction.fabric());
    }
}
