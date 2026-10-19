package io.github.xfacthd.framedblocks.platform.light;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.ApiStatus;

/**
 * The {@link AuxiliaryLightManager} of one chunk, a stateless view of the {@link AuxLightMap} held by the chunk.
 * Writes are only accepted by full chunks ({@link LevelChunk}), mirroring NeoForge where only level chunks have an
 * auxiliary light manager; reads work on every chunk holding a store (proto chunks being lit after loading)
 */
@ApiStatus.Internal
public final class ChunkAuxLightManager implements AuxiliaryLightManager
{
    private final ChunkAccess chunk;

    public ChunkAuxLightManager(ChunkAccess chunk)
    {
        this.chunk = chunk;
    }

    /**
     * Must be called on the thread owning the chunk. Re-checks the light at the given position if the stored value changed
     */
    @Override
    public boolean setLightAt(BlockPos pos, int light)
    {
        if (chunk instanceof LevelChunk levelChunk)
        {
            return AuxLight.set(levelChunk, pos, light);
        }
        return false;
    }

    @Override
    public boolean removeLightAt(BlockPos pos)
    {
        return setLightAt(pos, 0);
    }

    @Override
    public int getLightAt(BlockPos pos)
    {
        return AuxLight.get(chunk, pos);
    }
}
