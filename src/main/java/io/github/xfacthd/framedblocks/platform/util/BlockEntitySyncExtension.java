package io.github.xfacthd.framedblocks.platform.util;

import net.minecraft.network.Connection;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;

/**
 * Replacement for the client sync part of NeoForge's {@code IBlockEntityExtension}. Vanilla applies both the update tag
 * received with the chunk data and the data of a {@code ClientboundBlockEntityDataPacket} by calling
 * {@link BlockEntity#loadWithComponents(ValueInput)}, NeoForge routes them through {@code handleUpdateTag()} and
 * {@code onDataPacket()} which default to the same call.
 * <p>
 * Block entities implementing this interface receive the two calls instead of {@code loadWithComponents()}, the
 * dispatch is done by {@code MixinLevelChunkSync} (chunk data) and {@code MixinClientPacketListenerSync}
 * (block entity data packets). Implementations must call {@code loadWithComponents()} themselves if they need the
 * default behavior
 */
public interface BlockEntitySyncExtension
{
    /**
     * Called on the client when the update tag, gotten from {@link BlockEntity#getUpdateTag}, is received with the chunk data
     */
    void handleUpdateTag(ValueInput input);

    /**
     * Called on the client when a {@code ClientboundBlockEntityDataPacket} for this block entity is received
     */
    void onDataPacket(Connection net, ValueInput input);



    /**
     * Dispatches the update tag to the block entity, falling back to {@code loadWithComponents()} like NeoForge
     */
    static void handleUpdateTag(BlockEntity be, ValueInput input)
    {
        if (be instanceof BlockEntitySyncExtension ext)
        {
            ext.handleUpdateTag(input);
        }
        else
        {
            be.loadWithComponents(input);
        }
    }

    /**
     * Dispatches the update packet data to the block entity, falling back to {@code loadWithComponents()} like NeoForge
     */
    static void onDataPacket(BlockEntity be, Connection net, ValueInput input)
    {
        if (be instanceof BlockEntitySyncExtension ext)
        {
            ext.onDataPacket(net, input);
        }
        else
        {
            be.loadWithComponents(input);
        }
    }
}
