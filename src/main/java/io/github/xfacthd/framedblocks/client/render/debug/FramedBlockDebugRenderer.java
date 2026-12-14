package io.github.xfacthd.framedblocks.client.render.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.xfacthd.framedblocks.api.block.blockentity.IFramedBlockEntity;
import io.github.xfacthd.framedblocks.api.render.debug.AttachDebugRenderersEvent;
import io.github.xfacthd.framedblocks.api.render.debug.BlockDebugRenderer;
import io.github.xfacthd.framedblocks.common.config.DevToolsConfig;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.client.event.RenderLevelStageEvent;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class FramedBlockDebugRenderer
{
    private static final Map<BlockEntityType<?>, Set<BlockDebugRenderer<? extends IFramedBlockEntity>>> RENDERERS_BY_TYPE = new IdentityHashMap<>();
    private static final Set<BlockDebugRenderer<?>> RENDERERS = new ReferenceOpenHashSet<>();

    @SuppressWarnings("unchecked")
    private static void onRenderLevelStage(RenderLevelStageEvent.AfterEntities event)
    {
        boolean anyEnabled = false;
        for (BlockDebugRenderer<?> renderer : RENDERERS)
        {
            anyEnabled |= renderer.isEnabled();
        }
        if (!anyEnabled) return;

        HitResult hit = Minecraft.getInstance().hitResult;
        if (!(hit instanceof BlockHitResult blockHit)) return;

        ClientLevel level = Objects.requireNonNull(Minecraft.getInstance().level);
        BlockPos pos = blockHit.getBlockPos();
        if (!(level.getBlockEntity(pos) instanceof IFramedBlockEntity be)) return;

        Set<BlockDebugRenderer<?>> renderers = RENDERERS_BY_TYPE.get(be.getType());
        if (renderers == null || renderers.isEmpty()) return;

        DeltaTracker delta = event.getPartialTick();
        Camera camera = event.getCamera();
        PoseStack poseStack = event.getPoseStack();

        Vec3 offset = Vec3.atLowerCornerOf(pos).subtract(camera.getPosition());
        poseStack.pushPose();
        poseStack.translate(offset.x, offset.y, offset.z);

        float partialTick = delta.getGameTimeDeltaPartialTick(false);
        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        for (BlockDebugRenderer<? extends IFramedBlockEntity> renderer : renderers)
        {
            if (!renderer.isEnabled()) continue;

            poseStack.pushPose();
            ((BlockDebugRenderer<IFramedBlockEntity>) renderer).render(be, blockHit, partialTick, poseStack, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
        poseStack.popPose();
        buffer.endBatch();
    }

    public static void init()
    {
        if (Utils.PRODUCTION) return;

        ModEvents.post(new AttachDebugRenderersEvent((type, renderer) ->
        {
            RENDERERS_BY_TYPE.computeIfAbsent(type, $ -> new ReferenceOpenHashSet<>()).add(renderer);
            RENDERERS.add(renderer);
        }));

        ModEvents.addListener(RenderLevelStageEvent.AfterEntities.class, FramedBlockDebugRenderer::onRenderLevelStage);
    }

    private FramedBlockDebugRenderer() { }
}
