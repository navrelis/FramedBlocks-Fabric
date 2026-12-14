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
 * which the ghost block preview renders in). The particles are drawn last in the main pass of the frame graph, the
 * synthetic lambda of {@code LevelRenderer#addMainPass}
 */
@Mixin(LevelRenderer.class)
public abstract class MixinLevelRendererParticlePass
{
    @Shadow
    @Final
    private LevelRenderState levelRenderState;

    @Inject(
            method = "lambda$addMainPass$0",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;renderTranslucentParticles()V",
                    shift = At.Shift.AFTER
            )
    )
    private void framedblocks$postAfterParticles(CallbackInfo ci)
    {
        WorldRenderBridge.onAfterParticles(levelRenderState);
    }
}
