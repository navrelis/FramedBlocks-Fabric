package io.github.xfacthd.framedblocks.mixin.light;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.xfacthd.framedblocks.platform.light.AuxLight;
import io.github.xfacthd.framedblocks.platform.light.AuxLightHolder;
import io.github.xfacthd.framedblocks.platform.light.AuxLightMap;
import io.github.xfacthd.framedblocks.platform.light.AuxiliaryLightManager;
import io.github.xfacthd.framedblocks.platform.light.ChunkAuxLightManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkAccess.class)
public abstract class MixinChunkAccess implements AuxLightHolder
{
    // Written by the thread owning the chunk, read by the light engine and section compile threads
    @Unique
    @Nullable
    private volatile AuxLightMap framedblocks$auxLight = null;
    @Unique
    private final AuxiliaryLightManager framedblocks$auxLightManager = new ChunkAuxLightManager((ChunkAccess) (Object) this);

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

    @Override
    public AuxiliaryLightManager framedblocks$getAuxLightManager()
    {
        return framedblocks$auxLightManager;
    }

    /**
     * Predicate used by {@code findBlockLightSources()} (palette pre-check and per block) to find the light sources
     * when a chunk is lit from scratch. Stands in for NeoForge's {@code hasDynamicLightEmission()} check
     */
    @ModifyReturnValue(method = "lambda$findBlockLightSources$0", at = @At("RETURN"))
    private static boolean framedblocks$includeDynamicEmitters(boolean original, BlockState state)
    {
        return original || AuxLight.hasDynamicEmission(state);
    }
}
