package io.github.xfacthd.framedblocks.platform.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;

/**
 * Stand-in for NeoForge's {@code RenderLevelStageEvent} and the stages used by FramedBlocks.
 * Fabric counterparts: {@code WorldRenderEvents.AFTER_ENTITIES} and {@code WorldRenderEvents.AFTER_TRANSLUCENT}
 * <p>
 * Owner: N-B3 (posts the events through {@link io.github.xfacthd.framedblocks.platform.event.ModEvents})
 */
public abstract class RenderLevelStageEvent
{
    private final PoseStack poseStack;
    private final Camera camera;
    private final DeltaTracker partialTick;

    private RenderLevelStageEvent(PoseStack poseStack, Camera camera, DeltaTracker partialTick)
    {
        this.poseStack = poseStack;
        this.camera = camera;
        this.partialTick = partialTick;
    }

    public PoseStack getPoseStack()
    {
        return poseStack;
    }

    public Camera getCamera()
    {
        return camera;
    }

    public DeltaTracker getPartialTick()
    {
        return partialTick;
    }

    public static final class AfterEntities extends RenderLevelStageEvent
    {
        public AfterEntities(PoseStack poseStack, Camera camera, DeltaTracker partialTick)
        {
            super(poseStack, camera, partialTick);
        }
    }

    public static final class AfterParticles extends RenderLevelStageEvent
    {
        public AfterParticles(PoseStack poseStack, Camera camera, DeltaTracker partialTick)
        {
            super(poseStack, camera, partialTick);
        }
    }
}
