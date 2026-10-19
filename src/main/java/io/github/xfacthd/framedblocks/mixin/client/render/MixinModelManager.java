package io.github.xfacthd.framedblocks.mixin.client.render;

import io.github.xfacthd.framedblocks.platform.model.FramedModelLoadingPlugin;
import net.minecraft.client.resources.model.ModelManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Posts the {@code ModelEvent.BakingCompleted} replacement on the client thread once the reloaded models were applied,
 * before any chunk section is rebuilt with them (NeoForge posts the event from the same place)
 */
@Mixin(ModelManager.class)
public abstract class MixinModelManager
{
    @Inject(method = "apply", at = @At("RETURN"))
    private void framedblocks$fireBakingCompleted(CallbackInfo ci)
    {
        FramedModelLoadingPlugin.onModelsApplied();
    }
}
