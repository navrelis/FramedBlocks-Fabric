package io.github.xfacthd.framedblocks.mixin.light;

import io.github.xfacthd.framedblocks.platform.light.AuxLightHolder;
import io.github.xfacthd.framedblocks.platform.light.AuxLightMap;
import io.github.xfacthd.framedblocks.platform.light.AuxiliaryLightManager;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The light engine and the chunk serializer see full chunks through this wrapper while they are (re-)loaded or
 * saved, the store of the wrapped chunk is the only store of such a chunk
 */
@Mixin(ImposterProtoChunk.class)
public abstract class MixinImposterProtoChunk implements AuxLightHolder
{
    @Shadow
    @Final
    private LevelChunk wrapped;

    @Override
    @Nullable
    public AuxLightMap framedblocks$getAuxLight()
    {
        return ((AuxLightHolder) wrapped).framedblocks$getAuxLight();
    }

    @Override
    public void framedblocks$setAuxLight(@Nullable AuxLightMap lights)
    {
        ((AuxLightHolder) wrapped).framedblocks$setAuxLight(lights);
    }

    @Override
    public AuxiliaryLightManager framedblocks$getAuxLightManager()
    {
        return ((AuxLightHolder) wrapped).framedblocks$getAuxLightManager();
    }
}
