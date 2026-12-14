package io.github.xfacthd.framedblocks.platform.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.client.RenderStateData;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Bridges the Fabric {@link WorldRenderEvents} to the stand-ins of the NeoForge level rendering events which the
 * FramedBlocks renderers subscribe to through {@link ModEvents}. See {@code docs/port/contracts/n-b3.md} for the
 * full mapping:
 * <ul>
 *     <li>{@link ExtractBlockOutlineRenderStateEvent}: {@code AFTER_BLOCK_OUTLINE_EXTRACTION} (posting, cancelling),
 *     {@code BEFORE_BLOCK_OUTLINE} (custom renderers of the pass the outline state is rendered in, cancelling the
 *     vanilla outline) and {@code END_MAIN} (custom renderers of the translucent pass for non-translucent outline
 *     states, which vanilla renders but no Fabric event covers)</li>
 *     <li>{@link ExtractLevelRenderStateEvent}: {@code END_EXTRACTION}</li>
 *     <li>{@link RenderLevelStageEvent.AfterEntities}: {@code AFTER_ENTITIES}</li>
 *     <li>{@link RenderLevelStageEvent.AfterParticles}: no Fabric event, posted by the particle pass mixin
 *     ({@code MixinLevelRendererParticlePass}) through {@link #onAfterParticles}</li>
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
        WorldRenderEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register(WorldRenderBridge::onAfterBlockOutlineExtraction);
        WorldRenderEvents.END_EXTRACTION.register(WorldRenderBridge::onEndExtraction);
        WorldRenderEvents.AFTER_ENTITIES.register(WorldRenderBridge::onAfterEntities);
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register(WorldRenderBridge::onBeforeBlockOutline);
        WorldRenderEvents.END_MAIN.register(WorldRenderBridge::onEndMain);
    }

    /**
     * Called from the particle pass of the frame graph after the particles were rendered, see
     * {@code MixinLevelRendererParticlePass}
     */
    public static void onAfterParticles(LevelRenderState levelRenderState)
    {
        ModEvents.post(new RenderLevelStageEvent.AfterParticles(levelRenderState, new PoseStack()));
    }

    private static void onAfterBlockOutlineExtraction(WorldExtractionContext context, @Nullable HitResult hit)
    {
        LevelRenderState levelRenderState = context.worldState();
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

    private static void onEndExtraction(WorldExtractionContext context)
    {
        ModEvents.post(new ExtractLevelRenderStateEvent(context.worldState(), context.tickCounter()));
    }

    private static void onAfterEntities(WorldRenderContext context)
    {
        PoseStack poseStack = context.matrices();
        ModEvents.post(new RenderLevelStageEvent.AfterEntities(context.worldState(), poseStack != null ? poseStack : new PoseStack()));
    }

    /**
     * Called by Fabric in the pass (opaque or translucent) the outline state is rendered in, after vanilla's pass check
     */
    private static boolean onBeforeBlockOutline(WorldRenderContext context, BlockOutlineRenderState outlineState)
    {
        LevelRenderState levelRenderState = context.worldState();
        List<ExtractBlockOutlineRenderStateEvent.CustomBlockOutlineRenderer> renderers = RenderStateData.get(levelRenderState, OUTLINE_RENDERERS_KEY);
        PoseStack poseStack = context.matrices();
        if (renderers == null || poseStack == null) return true;

        boolean suppressVanilla = runCustomRenderers(renderers, outlineState, context.consumers(), poseStack, outlineState.isTranslucent(), levelRenderState);
        return !suppressVanilla;
    }

    /**
     * Vanilla renders the block outline twice, in the opaque and in the translucent pass, and Fabric only calls
     * {@code BEFORE_BLOCK_OUTLINE} in the pass matching {@link BlockOutlineRenderState#isTranslucent()}. NeoForge calls
     * the custom renderers in both passes, so the translucent pass of non-translucent outline states (the case of the
     * collapsible block indicator) is run here, directly after the translucent pass of the vanilla outline
     */
    private static void onEndMain(WorldRenderContext context)
    {
        LevelRenderState levelRenderState = context.worldState();
        BlockOutlineRenderState outlineState = levelRenderState.blockOutlineRenderState;
        PoseStack poseStack = context.matrices();
        if (outlineState == null || outlineState.isTranslucent() || poseStack == null) return;

        List<ExtractBlockOutlineRenderStateEvent.CustomBlockOutlineRenderer> renderers = RenderStateData.get(levelRenderState, OUTLINE_RENDERERS_KEY);
        if (renderers == null) return;

        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        runCustomRenderers(renderers, outlineState, bufferSource, poseStack, true, levelRenderState);
        bufferSource.endLastBatch();
    }

    private static boolean runCustomRenderers(
            List<ExtractBlockOutlineRenderStateEvent.CustomBlockOutlineRenderer> renderers,
            BlockOutlineRenderState outlineState,
            MultiBufferSource buffer,
            PoseStack poseStack,
            boolean translucentPass,
            LevelRenderState levelRenderState
    )
    {
        boolean suppressVanilla = false;
        for (ExtractBlockOutlineRenderStateEvent.CustomBlockOutlineRenderer renderer : renderers)
        {
            suppressVanilla |= renderer.render(outlineState, buffer, poseStack, translucentPass, levelRenderState);
        }
        return suppressVanilla;
    }

    private WorldRenderBridge() { }
}
