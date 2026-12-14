package xfacthd.framedblocks.mixin.light;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import xfacthd.framedblocks.platform.light.AuxLight;
import xfacthd.framedblocks.platform.light.AuxLightHolder;
import xfacthd.framedblocks.platform.light.AuxLightMap;

@Mixin(ChunkAccess.class)
public abstract class MixinChunkAccess implements AuxLightHolder, BlockGetter
{
    // Written by the thread owning the chunk, read by the light engine thread
    @Unique
    @Nullable
    private volatile AuxLightMap framedblocks$auxLight = null;

    @Override
    @Nullable
    public AuxLightMap framedblocks$getAuxLight()
    {
        return framedblocks$auxLight;
    }

    @Override
    public void framedblocks$setAuxLight(@Nullable AuxLightMap lights)
    {
        framedblocks$auxLight = lights;
    }

    /**
     * The light engine reads the emission of a position through its chunk, both when a position is re-checked and
     * when a chunk is lit from scratch
     */
    @Override
    public int getLightEmission(BlockPos pos)
    {
        return AuxLight.getEmission(getBlockState(pos), this, pos);
    }
}
