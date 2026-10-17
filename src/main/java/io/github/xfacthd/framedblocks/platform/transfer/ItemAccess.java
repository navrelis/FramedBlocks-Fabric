package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Stand-in for NeoForge's {@code ItemAccess}: access to a single stack in some inventory which can be modified in
 * place or replaced, i.e. when a bucket is emptied. Fabric counterpart: {@code ContainerItemContext}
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
     * {@return an access to the stack the given player holds in the given hand}
     */
    static ItemAccess forPlayerInteraction(Player player, InteractionHand hand)
    {
        // TODO N-C3: insert overflow into the player's inventory and drop what does not fit
        return new HandItemAccess(player, hand);
    }

    /**
     * Item access to an unattached stack
     */
    class StackItemAccess implements ItemAccess
    {
        protected ItemStack stack;

        protected StackItemAccess(ItemStack stack)
        {
            this.stack = stack;
        }

        @Override
        public ItemResource getResource()
        {
            return ItemResource.of(stack);
        }

        @Override
        public int getAmount()
        {
            return stack.getCount();
        }

        @Override
        public int insert(ItemResource resource, int amount, TransactionContext transaction)
        {
            // TODO N-C3
            return 0;
        }

        @Override
        public int extract(ItemResource resource, int amount, TransactionContext transaction)
        {
            // TODO N-C3
            return 0;
        }
    }

    /**
     * Item access to the stack in a player's hand
     */
    class HandItemAccess extends StackItemAccess
    {
        private final Player player;
        private final InteractionHand hand;

        protected HandItemAccess(Player player, InteractionHand hand)
        {
            super(player.getItemInHand(hand));
            this.player = player;
            this.hand = hand;
        }

        @Override
        public ItemResource getResource()
        {
            return ItemResource.of(player.getItemInHand(hand));
        }

        @Override
        public int getAmount()
        {
            return player.getItemInHand(hand).getCount();
        }
    }
}
