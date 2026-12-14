package io.github.xfacthd.framedblocks.platform.transfer;

import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;


/**
 * Stand-in for NeoForge's {@code ItemAccess}: access to a single stack in some inventory which can be modified in
 * place or replaced, i.e. when a bucket is emptied. Fabric counterpart: {@code ContainerItemContext}
 * <p>
 * Implementations: {@link #forStack(ItemStack)} is a leaf which modifies the given stack in place (own snapshot
 * participant), {@link #forPlayerInteraction(Player, InteractionHand)} and {@link #of(ContainerItemContext)} are
 * stateless views over a Fabric {@link ContainerItemContext}, which owns the participants of the inventory slot
 * <p>
 * Owner: N-C3
 */
public interface ItemAccess
{
    /**
     * {@return the resource currently accessible}
     */
    ItemResource getResource();

    /**
     * {@return the amount of the resource currently accessible}
     */
    int getAmount();

    /**
     * Inserts the given resource, replacing the current content if the accessed stack was fully extracted
     * @return the amount that was actually inserted
     */
    int insert(ItemResource resource, int amount, TransactionContext transaction);

    /**
     * Extracts the given resource from the accessed stack
     * @return the amount that was actually extracted
     */
    int extract(ItemResource resource, int amount, TransactionContext transaction);

    /**
     * Replacement for NeoForge's {@code ItemAccess#getCapability(ItemCapability)}
     */
    @Nullable
    default <T> T getCapability(ItemCapability<T, ItemAccess> capability)
    {
        return ItemCapabilityHelper.getCapability(getResource().toStack(getAmount()), capability, this);
    }

    /**
     * {@return an access to the given stack which modifies the stack in-place}
     */
    static ItemAccess forStack(ItemStack stack)
    {
        return new StackItemAccess(stack);
    }

    /**
     * {@return an access to the stack the given player holds in the given hand}. Inserted resources which do not fit
     * into the hand are offered to the player's inventory and dropped if the inventory is full. Creative players
     * never lose the stack in their hand (see {@link ContainerItemContext#forPlayerInteraction})
     */
    static ItemAccess forPlayerInteraction(Player player, InteractionHand hand)
    {
        return of(ContainerItemContext.forPlayerInteraction(player, hand));
    }

    /**
     * {@return an access backed by the given Fabric context}
     */
    static ItemAccess of(ContainerItemContext context)
    {
        if (context instanceof ItemAccessContext accessContext)
        {
            return accessContext.access();
        }
        return new ContextItemAccess(context);
    }

    /**
     * Item access to an unattached stack, the stack is modified in place. The access can only ever contain the item the
     * stack held when the access was created: an emptied stack can be refilled with that item (and any components), a
     * different item is rejected
     */
    class StackItemAccess implements ItemAccess
    {
        private final ItemStack stack;
        private final Item item;
        private final Participant participant = new Participant();

        protected StackItemAccess(ItemStack stack)
        {
            this.stack = stack;
            this.item = stack.isEmpty() ? Items.AIR : stack.getItem();
        }

        @Override
        public ItemResource getResource()
        {
            return ItemResource.of(stack);
        }

        @Override
        public int getAmount()
        {
            return stack.isEmpty() ? 0 : stack.getCount();
        }

        @Override
        public int insert(ItemResource resource, int amount, TransactionContext transaction)
        {
            if (amount <= 0 || resource.isEmpty() || item == Items.AIR || !resource.is(item))
            {
                return 0;
            }

            if (stack.isEmpty())
            {
                int inserted = Math.min(amount, resource.getMaxStackSize());
                participant.updateSnapshots(transaction.fabric());
                setState(stack, resource.getComponentsPatch(), inserted);
                return inserted;
            }

            if (!resource.matches(stack))
            {
                return 0;
            }
            int inserted = Math.min(amount, resource.getMaxStackSize() - stack.getCount());
            if (inserted <= 0)
            {
                return 0;
            }
            participant.updateSnapshots(transaction.fabric());
            stack.grow(inserted);
            return inserted;
        }

        @Override
        public int extract(ItemResource resource, int amount, TransactionContext transaction)
        {
            if (amount <= 0 || resource.isEmpty() || stack.isEmpty() || !resource.matches(stack))
            {
                return 0;
            }
            int extracted = Math.min(amount, stack.getCount());
            participant.updateSnapshots(transaction.fabric());
            stack.shrink(extracted);
            return extracted;
        }

        /**
         * Sets the component patch and the count of the stack in one step. Both have to be set together: vanilla reports
         * an empty patch for an empty stack ({@code count <= 0}), so resetting the components of an emptied stack would see
         * nothing to reset, the old components (i.e. the fluid of a drained tank item) would survive and
         * {@link ItemStack#applyComponents} would only add to them. The stack therefore gets a count of at least 1 while
         * the patch is replaced, and its final count afterwards, which is exactly 0 for an emptied stack
         */
        private static void setState(ItemStack stack, DataComponentPatch patch, int count)
        {
            stack.setCount(Math.max(count, 1));
            for (DataComponentType<?> type : patchedTypes(stack.getComponentsPatch()))
            {
                resetToPrototype(stack, type);
            }
            stack.applyComponents(patch);
            stack.setCount(count);
        }

        private static List<DataComponentType<?>> patchedTypes(DataComponentPatch patch)
        {
            DataComponentPatch.SplitResult split = patch.split();
            return Stream.concat(split.added().keySet().stream(), split.removed().stream()).toList();
        }

        private static <T> void resetToPrototype(ItemStack stack, DataComponentType<T> type)
        {
            stack.set(type, stack.getPrototype().get(type));
        }

        private record StackState(int count, DataComponentPatch patch) { }

        private final class Participant extends SnapshotParticipant<StackState>
        {
            @Override
            protected StackState createSnapshot()
            {
                return new StackState(stack.getCount(), stack.getComponentsPatch());
            }

            @Override
            protected void readSnapshot(StackState snapshot)
            {
                setState(stack, snapshot.patch(), snapshot.count());
            }
        }
    }
}
