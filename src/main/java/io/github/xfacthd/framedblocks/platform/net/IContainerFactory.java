package io.github.xfacthd.framedblocks.platform.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Stand-in for NeoForge's {@code IContainerFactory}: creates a menu on the client from the extra data written by the
 * server when opening the menu. Fabric counterpart: {@code ExtendedScreenHandlerType.ExtendedFactory}.
 * The only extra data FramedBlocks uses is a {@link net.minecraft.core.BlockPos}, see {@link MenuHelper}
 * <p>
 * Owner: N-C1
 */
@FunctionalInterface
public interface IContainerFactory<T extends AbstractContainerMenu>
{
    T create(int windowId, Inventory inv, FriendlyByteBuf data);
}
