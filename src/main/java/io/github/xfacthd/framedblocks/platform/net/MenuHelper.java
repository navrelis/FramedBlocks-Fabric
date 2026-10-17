package io.github.xfacthd.framedblocks.platform.net;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/**
 * Helpers for menus which receive a {@link BlockPos} from the server when they are opened.
 * Replaces NeoForge's {@code Player#openMenu(MenuProvider, BlockPos)} and {@code IMenuTypeExtension#create(IContainerFactory)}
 * <p>
 * Owner: N-C1
 */
public final class MenuHelper
{
    /**
     * Creates a menu type whose menus are created on the client from a {@link BlockPos} sent by the server
     */
    public static <T extends AbstractContainerMenu> MenuType<T> createPosMenuType(IContainerFactory<T> factory)
    {
        return new ExtendedScreenHandlerType<T, BlockPos>(
                (windowId, inv, pos) ->
                {
                    FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
                    buf.writeBlockPos(pos);
                    return factory.create(windowId, inv, buf);
                },
                BlockPos.STREAM_CODEC
        );
    }

    /**
     * Opens the menu of the given provider, sending the given position to the client. Only valid for menu types created
     * with {@link #createPosMenuType(IContainerFactory)}
     */
    public static void openMenu(Player player, MenuProvider provider, BlockPos pos)
    {
        player.openMenu(new ExtendedScreenHandlerFactory<BlockPos>()
        {
            @Override
            public BlockPos getScreenOpeningData(ServerPlayer player)
            {
                return pos;
            }

            @Override
            public Component getDisplayName()
            {
                return provider.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player)
            {
                return provider.createMenu(containerId, inventory, player);
            }
        });
    }

    private MenuHelper() { }
}
