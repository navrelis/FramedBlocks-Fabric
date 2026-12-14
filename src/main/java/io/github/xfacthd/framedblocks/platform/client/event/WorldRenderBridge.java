package io.github.xfacthd.framedblocks.platform.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/**
 * Bridges the Fabric {@link WorldRenderEvents} to the stand-ins of the NeoForge level rendering events which the
 * FramedBlocks renderers subscribe to through {@link ModEvents}
 * <p>
 * Owner: N-B3
 */
public final class WorldRenderBridge
{
    public static void init()
    {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> ModEvents.post(
                new RenderLevelStageEvent.AfterEntities(poseStack(context), context.camera(), context.tickCounter())
        ));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> ModEvents.post(
                new RenderLevelStageEvent.AfterParticles(poseStack(context), context.camera(), context.tickCounter())
        ));
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register(WorldRenderBridge::onBeforeBlockOutline);
    }

    private static PoseStack poseStack(WorldRenderContext context)
    {
        PoseStack poseStack = context.matrixStack();
        return poseStack != null ? poseStack : new PoseStack();
    }

    private static boolean onBeforeBlockOutline(WorldRenderContext context, @Nullable HitResult hit)
    {
        if (!context.blockOutlines() || !(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK)
        {
            return true;
        }
        if (context.consumers() == null) return true;

        RenderBlockOutlineEvent event = ModEvents.post(new RenderBlockOutlineEvent(
                blockHit,
                context.camera(),
                poseStack(context),
                context.consumers(),
                context.translucentBlockOutline(),
                Minecraft.getInstance().options.highContrastBlockOutline().get()
        ));
        return !event.isCanceled();
    }

    private WorldRenderBridge() { }
}
