package io.github.xfacthd.framedblocks.platform.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Stand-in for NeoForge's {@code ExtractBlockOutlineRenderStateEvent}: fired when the block outline render state is
 * extracted. Handlers can replace the vanilla outline by adding custom renderers and/or cancelling the event.
 * Fabric counterparts: {@code WorldRenderEvents.BEFORE_BLOCK_OUTLINE} and {@code AFTER_BLOCK_OUTLINE_EXTRACTION}
 * <p>
 * Owner: N-B3 (posts the event through {@link io.github.xfacthd.framedblocks.platform.event.ModEvents})
 */
public final class ExtractBlockOutlineRenderStateEvent
{
    private final BlockHitResult hitResult;
    private final LevelRenderState levelRenderState;
    private final Camera camera;
    private final boolean inTranslucentPass;
    private final boolean highContrast;
    private final List<CustomBlockOutlineRenderer> customRenderers = new ArrayList<>();
    private boolean canceled = false;

    public ExtractBlockOutlineRenderStateEvent(
            BlockHitResult hitResult, LevelRenderState levelRenderState, Camera camera, boolean inTranslucentPass, boolean highContrast
    )
    {
        this.hitResult = hitResult;
        this.levelRenderState = levelRenderState;
        this.camera = camera;
        this.inTranslucentPass = inTranslucentPass;
        this.highContrast = highContrast;
    }

    public BlockHitResult getHitResult()
    {
        return hitResult;
    }

    public LevelRenderState getLevelRenderState()
    {
        return levelRenderState;
    }

    public Camera getCamera()
    {
        return camera;
    }

    public boolean isInTranslucentPass()
    {
        return inTranslucentPass;
    }

    public boolean isHighContrast()
    {
        return highContrast;
    }

    public void addCustomRenderer(CustomBlockOutlineRenderer renderer)
    {
        customRenderers.add(renderer);
    }

    public List<CustomBlockOutlineRenderer> getCustomRenderers()
    {
        return customRenderers;
    }

    public boolean isCanceled()
    {
        return canceled;
    }

    public void setCanceled(boolean canceled)
    {
        this.canceled = canceled;
    }

    @FunctionalInterface
    public interface CustomBlockOutlineRenderer
    {
        /**
         * @return true if the vanilla outline is to be suppressed
         */
        boolean render(
                BlockOutlineRenderState renderState,
                MultiBufferSource buffer,
                PoseStack poseStack,
                boolean translucentPass,
                LevelRenderState levelRenderState
        );
    }
}
