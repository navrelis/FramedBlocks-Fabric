package io.github.xfacthd.framedblocks.mixin;

import io.github.xfacthd.framedblocks.FramedBlocks;
import io.github.xfacthd.framedblocks.common.config.ServerConfig;
import net.minecraft.SystemReport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replacement for NeoForge's {@code CrashReportCallables.registerCrashCallable()}: adds the "FramedBlocks BlockEntity Warning"
 * section to every system report (which is part of each crash report) while the {@code allowBlockEntities} setting is
 * enabled. {@link FramedBlocks#isInitialized()} guards the early {@code SystemReport} created before the mod is
 * initialized, so that no config or registry class is loaded by this mixin that early
 */
@Mixin(SystemReport.class)
public abstract class MixinSystemReport
{
    @Shadow
    public abstract void setDetail(String name, String value);

    @Inject(method = "<init>", at = @At("RETURN"))
    private void framedblocks$addBlockEntityWarning(CallbackInfo ci)
    {
        if (FramedBlocks.isInitialized() && ServerConfig.VIEW.allowBlockEntities())
        {
            setDetail("FramedBlocks BlockEntity Warning", FramedBlocks.getBlockEntityWarning());
        }
    }
}
