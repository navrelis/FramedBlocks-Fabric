package io.github.xfacthd.framedblocks.platform.util;

import net.minecraft.world.item.ItemInstance;

/**
 * Implemented by {@link net.minecraft.world.item.Item}s which provide custom {@link ItemAbility}s
 */
public interface ItemAbilityProvider
{
    boolean canPerformAction(ItemInstance stack, ItemAbility ability);
}
