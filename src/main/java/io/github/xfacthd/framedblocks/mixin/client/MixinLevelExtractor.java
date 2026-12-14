package io.github.xfacthd.framedblocks.mixin.client;

import io.github.xfacthd.framedblocks.client.util.CacheCleaner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public class MixinLevelExtractor
{
    @Unique
    private boolean framedblocks$lastCutoutLeaves;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void framedblocks$captureInitialCutoutLeaves(CallbackInfo ci)
    {
        framedblocks$lastCutoutLeaves = Minecraft.getInstance().options.cutoutLeaves().get();
    }

    @Inject(method = "allChanged", at = @At("HEAD"))
    private void framedblocks$handleRedrawOnCutoutLeavesChange(CallbackInfo ci)
    {
        boolean cutoutLeaves = Minecraft.getInstance().options.cutoutLeaves().get();
        if (cutoutLeaves != framedblocks$lastCutoutLeaves)
        {
            framedblocks$lastCutoutLeaves = cutoutLeaves;
            CacheCleaner.clearModelCaches(CacheCleaner.Reason.SETTINGS_CHANGED);
        }
    }
}
