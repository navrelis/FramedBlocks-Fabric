package io.github.xfacthd.framedblocks.common.data.camo.fluid;

import io.github.xfacthd.framedblocks.platform.transfer.ItemAccess;
import io.github.xfacthd.framedblocks.platform.transfer.ItemResource;
import io.github.xfacthd.framedblocks.platform.transfer.ResourceStack;
import io.github.xfacthd.framedblocks.platform.transfer.TransactionContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

final class FluidCamoCraftingItemAccess implements ItemAccess
{
    private final ItemAccess stackAccess;
    private final Item item;
    @Nullable
    private ResourceStack<ItemResource> capturedRemainder = null;

    public FluidCamoCraftingItemAccess(ItemStack stack)
    {
        this.stackAccess = ItemAccess.forStack(stack);
        this.item = stack.getItem();
    }

    @Override
    public ItemResource getResource()
    {
        return stackAccess.getResource();
    }

    @Override
    public int getAmount()
    {
        return stackAccess.getAmount();
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction)
    {
        if (resource.is(item))
        {
            return stackAccess.insert(resource, amount, transaction);
        }

        // Capture "incompatible" items such as buckets resulting from emptying filled buckets
        capturedRemainder = new ResourceStack<>(resource, amount);
        return amount;
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction)
    {
        return stackAccess.extract(resource, amount, transaction);
    }

    public ItemStack computeRemainder()
    {
        if (capturedRemainder != null)
        {
            return capturedRemainder.resource().toStack(capturedRemainder.amount());
        }
        return stackAccess.getResource().toStack();
    }
}
