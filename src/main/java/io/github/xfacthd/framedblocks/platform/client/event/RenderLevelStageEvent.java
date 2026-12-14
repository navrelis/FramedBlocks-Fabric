package io.github.xfacthd.framedblocks.platform.client.event;

import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/**
 * Stand-in for NeoForge's {@code RenderLevelStageEvent} and the stages used by FramedBlocks.
 * Fabric counterparts: {@code WorldRenderEvents.AFTER_ENTITIES} and, for {@link AfterParticles}, none
 * (see the port map, risk 1 / section 3.1)
 * <p>
 * Owner: N-B3 (posts the events through {@link io.github.xfacthd.framedblocks.platform.event.ModEvents})
 */
public abstract class RenderLevelStageEvent
{
    private final LevelRenderState levelRenderState;
    private final PoseStack poseStack;

    private RenderLevelStageEvent(LevelRenderState levelRenderState, PoseStack poseStack)
    {
        this.levelRenderState = levelRenderState;
        this.poseStack = poseStack;
    }

    public LevelRenderState getLevelRenderState()
    {
        return levelRenderState;
    }

    public PoseStack getPoseStack()
    {
        return poseStack;
    }

    public static final class CollectSubmits extends RenderLevelStageEvent
    {
        private final SubmitNodeCollector submitNodeCollector;

        public CollectSubmits(LevelRenderState levelRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector)
        {
            super(levelRenderState, poseStack);
            this.submitNodeCollector = submitNodeCollector;
        }

        public SubmitNodeCollector getSubmitNodeCollector()
        {
            return submitNodeCollector;
        }
    }

    public static final class AfterParticles extends RenderLevelStageEvent
    {
        public AfterParticles(LevelRenderState levelRenderState, PoseStack poseStack)
        {
            super(levelRenderState, poseStack);
        }
    }
}
