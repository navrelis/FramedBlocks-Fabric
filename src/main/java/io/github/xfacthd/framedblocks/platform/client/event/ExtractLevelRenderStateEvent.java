package io.github.xfacthd.framedblocks.platform.client.event;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/**
 * Stand-in for NeoForge's {@code ExtractLevelRenderStateEvent}: fired when the level render state is extracted.
 * Fabric counterpart: {@code WorldRenderEvents.END_EXTRACTION}
 * <p>
 * Owner: N-B3 (posts the event through {@link io.github.xfacthd.framedblocks.platform.event.ModEvents})
 */
public final class ExtractLevelRenderStateEvent
{
    private final LevelRenderState renderState;
    private final DeltaTracker deltaTracker;

    public ExtractLevelRenderStateEvent(LevelRenderState renderState, DeltaTracker deltaTracker)
    {
        this.renderState = renderState;
        this.deltaTracker = deltaTracker;
    }

    public LevelRenderState getRenderState()
    {
        return renderState;
    }

    public DeltaTracker getDeltaTracker()
    {
        return deltaTracker;
    }
}
