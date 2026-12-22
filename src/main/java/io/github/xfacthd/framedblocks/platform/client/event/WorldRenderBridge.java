package io.github.xfacthd.framedblocks.platform.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.client.RenderStateData;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Bridges the Fabric {@link LevelRenderEvents} to the stand-ins of the NeoForge level rendering events which the
 * FramedBlocks renderers subscribe to through {@link ModEvents}. See {@code docs/port/contracts/n-b3.md} for the
 * full mapping:
 * <ul>
 *     <li>{@link ExtractBlockOutlineRenderStateEvent}: {@code AFTER_BLOCK_OUTLINE_EXTRACTION} (posting, cancelling),
 *     {@code BEFORE_BLOCK_OUTLINE} (custom renderers, cancelling the vanilla outline)</li>
 *     <li>{@link ExtractLevelRenderStateEvent}: {@code END_EXTRACTION}</li>
 *     <li>{@link RenderLevelStageEvent.CollectSubmits}: {@code COLLECT_SUBMITS}</li>
 * </ul>
 * <p>
 * Owner: N-B3
 */
public final class WorldRenderBridge
{
    private static final ContextKey<List<ExtractBlockOutlineRenderStateEvent.CustomBlockOutlineRenderer>> OUTLINE_RENDERERS_KEY =
            new ContextKey<>(Utils.id("custom_outline_renderers"));

    public static void init()
    {
        LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register(WorldRenderBridge::onAfterBlockOutlineExtraction);
        LevelExtractionEvents.END_EXTRACTION.register(WorldRenderBridge::onEndExtraction);
        LevelRenderEvents.COLLECT_SUBMITS.register(WorldRenderBridge::onCollectSubmits);
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register(WorldRenderBridge::onBeforeBlockOutline);
    }

    private static void onAfterBlockOutlineExtraction(LevelExtractionContext context, @Nullable HitResult hit)
    {
        LevelRenderState levelRenderState = context.levelState();
        BlockOutlineRenderState vanillaState = levelRenderState.blockOutlineRenderState;
        // Vanilla extracted no outline (no block hit, air, outside of the world border): nothing to decorate
        if (vanillaState == null || !(hit instanceof BlockHitResult blockHit)) return;

        ExtractBlockOutlineRenderStateEvent event = ModEvents.post(new ExtractBlockOutlineRenderStateEvent(
                blockHit,
                levelRenderState,
                context.camera(),
                vanillaState.isTranslucent(),
                vanillaState.highContrast()
        ));

        // Cancelling suppresses the vanilla outline unless the listeners replaced the state with their own
        if (event.isCanceled() && levelRenderState.blockOutlineRenderState == vanillaState)
        {
            levelRenderState.blockOutlineRenderState = null;
        }
        if (levelRenderState.blockOutlineRenderState != null && !event.getCustomRenderers().isEmpty())
        {
            RenderStateData.set(levelRenderState, OUTLINE_RENDERERS_KEY, List.copyOf(event.getCustomRenderers()));
        }
    }

    private static void onEndExtraction(LevelExtractionContext context)
    {
        ModEvents.post(new ExtractLevelRenderStateEvent(context.levelState(), context.deltaTracker()));
    }

    private static void onCollectSubmits(LevelSubmitContext context)
    {
        ModEvents.post(new RenderLevelStageEvent.CollectSubmits(context.levelState(), context.poseStack(), context.submitNodeCollector()));
    }

    /**
     * Called by Fabric when the block outline is submitted
     */
    private static boolean onBeforeBlockOutline(LevelSubmitContext context, BlockOutlineRenderState outlineState)
    {
        LevelRenderState levelRenderState = context.levelState();
        List<ExtractBlockOutlineRenderStateEvent.CustomBlockOutlineRenderer> renderers = RenderStateData.get(levelRenderState, OUTLINE_RENDERERS_KEY);
        PoseStack poseStack = context.poseStack();
        if (renderers == null || poseStack == null) return true;

        boolean suppressVanilla = runCustomRenderers(renderers, outlineState, context.submitNodeCollector(), poseStack, levelRenderState);
        return !suppressVanilla;
    }

    private static boolean runCustomRenderers(
            List<ExtractBlockOutlineRenderStateEvent.CustomBlockOutlineRenderer> renderers,
            BlockOutlineRenderState outlineState,
            SubmitNodeCollector collector,
            PoseStack poseStack,
            LevelRenderState levelRenderState
    )
    {
        boolean suppressVanilla = false;
        for (ExtractBlockOutlineRenderStateEvent.CustomBlockOutlineRenderer renderer : renderers)
        {
            suppressVanilla |= renderer.render(outlineState, collector, poseStack, levelRenderState);
        }
        return suppressVanilla;
    }

    private WorldRenderBridge() { }
}
