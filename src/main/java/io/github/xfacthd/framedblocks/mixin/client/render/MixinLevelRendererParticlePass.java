package io.github.xfacthd.framedblocks.mixin.client.render;

import io.github.xfacthd.framedblocks.platform.client.event.WorldRenderBridge;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric API has no world render event after the particles are drawn (NeoForge's {@code RenderLevelStageEvent.AfterParticles}
 * which the ghost block preview renders in). The particle pass of the frame graph is the synthetic lambda
 * {@code method_62213(GpuBufferSlice, ResourceHandle, ResourceHandle)V} of {@code LevelRenderer#addParticlesPass}
 * (same naming as Fabric API's own {@code LevelRendererMixin} uses for {@code method_62214}, the main pass lambda), the
 * injection at its RETURN runs after {@code renderAllFeatures()} drew the particles and {@code ParticlesRenderState#reset()}
 */
@Mixin(LevelRenderer.class)
public abstract class MixinLevelRendererParticlePass
{
    @Shadow
    @Final
    private LevelRenderState levelRenderState;

    @Inject(method = "method_62213", at = @At("RETURN"))
    private void framedblocks$postAfterParticles(CallbackInfo ci)
    {
        WorldRenderBridge.onAfterParticles(levelRenderState);
    }
}
