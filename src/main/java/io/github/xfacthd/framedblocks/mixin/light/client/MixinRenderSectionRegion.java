package io.github.xfacthd.framedblocks.mixin.light.client;

import io.github.xfacthd.framedblocks.platform.light.AuxLightLevelSource;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Render regions copy the block states of the sections around the compiled section but not the chunks holding the
 * stored emissions, those are read from the client level instead. Reading the client chunk storage from a section
 * compile thread is safe (atomic array of chunks, see {@code AuxLightMap} for the store itself)
 */
@Mixin(RenderSectionRegion.class)
public abstract class MixinRenderSectionRegion implements AuxLightLevelSource
{
    @Shadow
    @Final
    private ClientLevel level;

    @Override
    public BlockGetter framedblocks$getAuxLightSource()
    {
        return level;
    }
}
