package io.github.xfacthd.framedblocks.common.capability.item;

import io.github.xfacthd.framedblocks.common.menu.FramedStorageMenu;
import io.github.xfacthd.framedblocks.platform.transfer.IndexModifier;
import io.github.xfacthd.framedblocks.platform.transfer.ItemResource;
import io.github.xfacthd.framedblocks.platform.transfer.ResourceHandler;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public interface IStorageBlockItemResourceHandler extends ResourceHandler<ItemResource>
{
    FramedStorageMenu createMenu(int windowId, Inventory inv);

    boolean stillValid(Player player);

    void open();

    void close();

    /**
     * Called when a menu on this handler is closed by the given player, defaults to {@link #close()}
     */
    default void close(Player player)
    {
        close();
    }

    IndexModifier<ItemResource> getIndexModifier();
}
