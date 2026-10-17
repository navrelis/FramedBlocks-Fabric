package io.github.xfacthd.framedblocks.common.data.cullupdate;

import io.github.xfacthd.framedblocks.common.net.payload.clientbound.ClientboundCullingUpdatePayload;
import io.github.xfacthd.framedblocks.platform.net.PacketDistributor;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Map;

public final class CullingUpdateTracker
{
    private static final Map<ResourceKey<Level>, Long2ObjectMap<LongSet>> UPDATED_POSITIONS = new Reference2ObjectOpenHashMap<>();

    // Send updates at the start of the next tick to ensure receipt after block update packet
    public static void onServerLevelTick(ServerLevel level)
    {
        ResourceKey<Level> dim = level.dimension();
        Long2ObjectMap<LongSet> chunks = UPDATED_POSITIONS.get(dim);
        if (chunks != null && !chunks.isEmpty())
        {
            for (Long2ObjectMap.Entry<LongSet> entry : chunks.long2ObjectEntrySet())
            {
                long chunk = entry.getLongKey();
                PacketDistributor.sendToPlayersTrackingChunk(
                        level,
                        new ChunkPos(chunk),
                        new ClientboundCullingUpdatePayload(chunk, entry.getValue())
                );
            }
            chunks.clear();
        }
    }

    public static void onServerShutdown(@SuppressWarnings("unused") MinecraftServer server)
    {
        UPDATED_POSITIONS.clear();
    }

    public static void enqueueCullingUpdate(Level level, BlockPos pos)
    {
        UPDATED_POSITIONS.computeIfAbsent(level.dimension(), $ -> new Long2ObjectOpenHashMap<>())
                .computeIfAbsent(ChunkPos.asLong(pos), $ -> new LongArraySet())
                .add(pos.asLong());
    }



    private CullingUpdateTracker() { }
}
