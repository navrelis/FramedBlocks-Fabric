package io.github.xfacthd.framedblocks.platform.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Stand-in for NeoForge's {@code RenderHighlightEvent.Block}, posted in the opaque and in the translucent outline pass
 */
public final class RenderBlockOutlineEvent
{
    private final BlockHitResult hitResult;
    private final Camera camera;
    private final PoseStack poseStack;
    private final MultiBufferSource buffer;
    private final boolean inTranslucentPass;
    private final boolean highContrast;
    private boolean canceled = false;

    public RenderBlockOutlineEvent(
            BlockHitResult hitResult, Camera camera, PoseStack poseStack, MultiBufferSource buffer, boolean inTranslucentPass, boolean highContrast
    )
    {
        this.hitResult = hitResult;
        this.camera = camera;
        this.poseStack = poseStack;
        this.buffer = buffer;
        this.inTranslucentPass = inTranslucentPass;
        this.highContrast = highContrast;
    }

    public BlockHitResult getHitResult()
    {
        return hitResult;
    }

    public Camera getCamera()
    {
        return camera;
    }

    public PoseStack getPoseStack()
    {
        return poseStack;
    }

    public MultiBufferSource getMultiBufferSource()
    {
        return buffer;
    }

    public boolean isInTranslucentPass()
    {
        return inTranslucentPass;
    }

    public boolean isHighContrast()
    {
        return highContrast;
    }

    public boolean isCanceled()
    {
        return canceled;
    }

    public void setCanceled(boolean canceled)
    {
        this.canceled = canceled;
    }
}
