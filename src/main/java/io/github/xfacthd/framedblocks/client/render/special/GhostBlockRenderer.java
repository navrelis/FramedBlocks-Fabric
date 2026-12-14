package io.github.xfacthd.framedblocks.client.render.special;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.xfacthd.framedblocks.api.block.overlay.BlockOverlay;
import io.github.xfacthd.framedblocks.api.camo.CamoList;
import io.github.xfacthd.framedblocks.api.ghost.GhostRenderBehaviour;
import io.github.xfacthd.framedblocks.api.ghost.RegisterGhostRenderBehavioursEvent;
import io.github.xfacthd.framedblocks.api.model.util.ModelUtils;
import io.github.xfacthd.framedblocks.api.util.FramedConstants;
import io.github.xfacthd.framedblocks.api.util.SingleBlockFakeLevel;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.client.render.util.GhostVertexConsumer;
import io.github.xfacthd.framedblocks.common.config.ClientConfig;
import io.github.xfacthd.framedblocks.platform.client.RenderStateData;
import io.github.xfacthd.framedblocks.platform.client.event.ExtractLevelRenderStateEvent;
import io.github.xfacthd.framedblocks.platform.client.event.RenderLevelStageEvent;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import net.fabricmc.fabric.api.renderer.v1.render.BlockVertexConsumerProvider;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;

@SuppressWarnings("ConstantConditions")
public final class GhostBlockRenderer
{
    private static final Map<Item, GhostRenderBehaviour> RENDER_BEHAVIOURS = new IdentityHashMap<>();
    private static final GhostRenderBehaviour DEFAULT_BEHAVIOUR = new GhostRenderBehaviour() {};
    private static final String DEBUG_NAME = FramedConstants.MOD_ID + "_ghost_block";
    private static final float SCALE = 1.0001F;
    // Opaque, cutout and translucent parts are buffered and drawn separately (in this order, only the translucent part
    // is sorted), the render layer of each quad is decided by the model through the Fabric Renderer API
    private static final int SLOT_SOLID = 0;
    private static final int SLOT_CUTOUT = 1;
    private static final int SLOT_TRANSLUCENT = 2;
    private static final int SLOT_COUNT = 3;
    private static final ByteBufferBuilder[] BUFFER_BUILDERS = Util.make(new ByteBufferBuilder[SLOT_COUNT], builders ->
    {
        for (int i = 0; i < builders.length; i++)
        {
            builders[i] = new ByteBufferBuilder(RenderType.TRANSIENT_BUFFER_SIZE);
        }
    });
    private static final ContextKey<List<GhostRenderState>> DATA_KEY = new ContextKey<>(Utils.id("placement_preview"));

    private static void onExtractRenderState(ExtractLevelRenderStateEvent event)
    {
        if (!ClientConfig.VIEW.showGhostBlocks())
        {
            return;
        }

        ProfilerFiller profiler = Profiler.get();
        profiler.push(DEBUG_NAME);
        try
        {
            tryExtractGhostBlock(event.getRenderState(), profiler);
        }
        catch (Throwable t)
        {
            CrashReport report = CrashReport.forThrowable(t, "FramedBlocks: Extracting placement preview render state");

            CrashReportCategory category = report.addCategory("Placement preview context");
            mc().player.fillCrashReportCategory(category);
            category.setDetail("Rotation", mc().player.getYRot());
            category.setDetail("Direction", mc().player.getDirection());
            category.setDetail("Held item", Utils.formatItemStack(mc().player.getMainHandItem()));
            category.setDetail("Level", mc().level);
            category.setDetail("Hit result", Utils.formatHitResult(mc().hitResult));
            // Nuke pointless stacktrace spam
            category.trimStacktrace(category.getStacktrace().length);

            throw new ReportedException(report);
        }
        finally
        {
            profiler.pop(); // DEBUG_NAME
        }
    }

    private static void tryExtractGhostBlock(LevelRenderState renderState, ProfilerFiller profiler)
    {
        if (mc().player.isSpectator())
        {
            return;
        }
        if (!(mc().hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
        {
            return;
        }

        ItemStack stack = mc().player.getMainHandItem();
        if (stack.isEmpty())
        {
            return;
        }

        GhostRenderBehaviour behaviour = RENDER_BEHAVIOURS.getOrDefault(stack.getItem(), DEFAULT_BEHAVIOUR);

        profiler.push("get_stack");
        ItemStack proxiedStack = behaviour.getProxiedStack(stack);
        profiler.pop(); //get_stack

        profiler.push("may_render");
        if (!behaviour.mayRender(stack, proxiedStack))
        {
            profiler.pop(); //may_render
            return;
        }
        profiler.pop(); //may_render

        profiler.push("make_context");
        BlockPlaceContext context = new BlockPlaceContext(mc().player, InteractionHand.MAIN_HAND, stack, hit);
        BlockState hitState = mc().level.getBlockState(hit.getBlockPos());
        profiler.pop(); //make_context

        int passCount = behaviour.getPassCount(stack, proxiedStack);
        List<GhostRenderState> renderStates = new ArrayList<>(passCount);
        for (int pass = 0; pass < passCount; pass++)
        {
            if (!extractGhostBlock(renderStates, profiler, behaviour, stack, proxiedStack, hit, context, hitState, pass))
            {
                break;
            }
        }
        if (!renderStates.isEmpty())
        {
            RenderStateData.set(renderState, DATA_KEY, renderStates);
        }
    }

    private static boolean extractGhostBlock(
            List<GhostRenderState> renderStates,
            ProfilerFiller profiler,
            GhostRenderBehaviour behaviour,
            ItemStack stack,
            ItemStack proxiedStack,
            BlockHitResult hit,
            BlockPlaceContext context,
            BlockState hitState,
            int renderPass
    )
    {
        profiler.push("get_state");
        BlockState renderState = behaviour.getRenderState(stack, proxiedStack, hit, context, hitState, renderPass);
        profiler.pop(); //get_state
        if (renderState == null)
        {
            return true;
        }

        profiler.push("get_pos");
        BlockPos renderPos = behaviour.getRenderPos(stack, proxiedStack, hit, context, hitState, context.getClickedPos(), renderPass);
        profiler.popPush("can_render"); //get_pos
        if (renderPass == 0 && !behaviour.canRenderAt(stack, proxiedStack, hit, context, hitState, renderState, renderPos))
        {
            profiler.pop(); //can_render
            return false;
        }
        profiler.pop(); //can_render

        profiler.push("get_camo");
        CamoList camo = behaviour.readCamo(stack, proxiedStack, renderPass);
        camo = behaviour.postProcessCamo(stack, proxiedStack, context, renderState, renderPass, camo);
        profiler.popPush("get_overlay"); // get_camo
        Holder<BlockOverlay> overlay = behaviour.readBlockOverlay(stack, proxiedStack, renderPass);
        profiler.popPush("build_modeldata"); //get_overlay
        ModelData modelData = behaviour.buildModelData(stack, proxiedStack, context, renderState, renderPass, camo, overlay);
        profiler.pop(); //get_camo

        profiler.push("append_modeldata");
        modelData = behaviour.appendModelData(stack, proxiedStack, context, renderState, renderPass, modelData);
        profiler.pop(); //append_modeldata

        profiler.push("get_render_offset");
        Vector3fc renderOffset = behaviour.getRenderOffset(stack, proxiedStack, context, renderState, renderPass, modelData);
        profiler.pop(); //get_render_offset

        renderStates.add(new GhostRenderState(renderPos, renderState, renderOffset, modelData));

        return true;
    }

    private static void onRenderLevelStage(RenderLevelStageEvent.AfterParticles event)
    {
        ProfilerFiller profiler = Profiler.get();
        profiler.push(DEBUG_NAME);

        List<GhostRenderState> renderStates = RenderStateData.get(event.getLevelRenderState(), DATA_KEY);
        if (renderStates == null)
        {
            profiler.pop(); // DEBUG_NAME
            return;
        }

        profiler.push("setup_buffer");
        GhostBlockRenderConfig config = GhostBlockRenderConfig.get();
        LayerBuffers buffers = new LayerBuffers(config.getPipeline(), ClientConfig.VIEW.getGhostRenderOpacity());
        profiler.pop(); //setup_buffer

        profiler.push("render_all");
        PoseStack poseStack = event.getPoseStack();
        for (GhostRenderState renderState : renderStates)
        {
            doRenderGhostBlock(buffers, poseStack, profiler, renderState);
        }
        profiler.pop(); // render_all

        profiler.push("upload");
        for (int slot = 0; slot < SLOT_COUNT; slot++)
        {
            BufferBuilder buffer = buffers.builders[slot];
            if (buffer == null) continue;

            MeshData meshData = buffer.build();
            if (meshData != null)
            {
                try (meshData)
                {
                    uploadAndDraw(config, meshData, slot);
                }
            }
        }
        profiler.pop(); //upload

        profiler.pop();
    }

    private static void doRenderGhostBlock(BlockVertexConsumerProvider buffers, PoseStack poseStack, ProfilerFiller profiler, GhostRenderState renderState)
    {
        profiler.push("prepare");
        BlockPos pos = renderState.pos;
        BlockState state = renderState.state;
        Vec3 offset = Vec3.atLowerCornerOf(pos).subtract(mc().gameRenderer.getMainCamera().position());
        BlockAndTintGetter level = SingleBlockFakeLevel.atPos(mc().level, pos, state, renderState.modelData);
        profiler.pop(); //prepare

        profiler.push("render");
        BlockStateModel model = ModelUtils.getModel(state);
        poseStack.pushPose();
        Vector3fc renderOffset = renderState.offset;
        poseStack.translate(renderOffset.x(), renderOffset.y(), renderOffset.z());
        poseStack.translate(offset.x + .5, offset.y + .5, offset.z + .5);
        poseStack.scale(SCALE, SCALE, SCALE); // Scale up very slightly to avoid z-fighting with replaceable blocks like snow layers
        poseStack.translate(-.5F, -.5F, -.5F);
        // Fabric Renderer API path: the model emits its quads with the level context (camo from the fake level's render data)
        // and every quad is buffered in the buffer of its own render layer
        mc().getBlockRenderer().getModelRenderer().render(
                level, model, state, pos, poseStack, buffers, false, state.getSeed(pos), OverlayTexture.NO_OVERLAY
        );
        poseStack.popPose();
        profiler.pop(); //render
    }

    private static void uploadAndDraw(GhostBlockRenderConfig config, MeshData meshData, int slot)
    {
        if (slot == SLOT_TRANSLUCENT)
        {
            meshData.sortQuads(BUFFER_BUILDERS[slot], RenderSystem.getProjectionType().vertexSorting());
        }

        RenderPipeline pipeline = config.getPipeline();
        VertexFormat vertexFormat = pipeline.getVertexFormat();
        GpuBuffer vertexBuffer = vertexFormat.uploadImmediateVertexBuffer(meshData.vertexBuffer());
        GpuBuffer indexBuffer;
        VertexFormat.IndexType indexType;
        if (meshData.indexBuffer() != null)
        {
            indexBuffer = vertexFormat.uploadImmediateIndexBuffer(meshData.indexBuffer());
            indexType = meshData.drawState().indexType();
        }
        else
        {
            RenderSystem.AutoStorageIndexBuffer autoIndexBuffer = RenderSystem.getSequentialBuffer(meshData.drawState().mode());
            indexBuffer = autoIndexBuffer.getBuffer(meshData.drawState().indexCount());
            indexType = autoIndexBuffer.type();
        }

        GpuBufferSlice dynamicUniforms = RenderSystem.getDynamicUniforms()
                .writeTransform(
                        RenderSystem.getModelViewMatrix(),
                        new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                        new Vector3f(),
                        new Matrix4f(),
                        0.0F
                );

        RenderTarget target = config.getRenderTarget();
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> DEBUG_NAME,
                target.getColorTextureView(),
                OptionalInt.empty(),
                target.getDepthTextureView(),
                OptionalDouble.empty()
        ))
        {
            renderPass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", dynamicUniforms);
            renderPass.setVertexBuffer(0, vertexBuffer);
            renderPass.setIndexBuffer(indexBuffer, indexType);

            config.setupSamplers(renderPass);

            renderPass.drawIndexed(0, 0, meshData.drawState().indexCount(), 1);
        }
    }

    public static void init()
    {
        ModEvents.post(new RegisterGhostRenderBehavioursEvent(
                (behaviour, blocks) ->
                {
                    Preconditions.checkNotNull(behaviour, "GhostRenderBehaviour must be non-null");
                    Preconditions.checkArgument(blocks.length > 0, "At least one block must be provided to register a GhostRenderBehaviour");

                    for (Block block : blocks)
                    {
                        Item item = block.asItem();
                        Preconditions.checkState(item instanceof BlockItem, "Block %s must have an associated BlockItem", block);
                        RENDER_BEHAVIOURS.put(item, behaviour);
                    }
                },
                (behaviour, items) ->
                {
                    Preconditions.checkNotNull(behaviour, "GhostRenderBehaviour must be non-null");
                    Preconditions.checkArgument(items.length > 0, "At least one item must be provided to register a GhostRenderBehaviour");

                    for (Item item : items)
                    {
                        Preconditions.checkNotNull(item);
                        RENDER_BEHAVIOURS.put(item, behaviour);
                    }
                }
        ));

        // Posted by WorldRenderBridge: END_EXTRACTION for the extraction, the particle pass mixin for AfterParticles
        ModEvents.addListener(ExtractLevelRenderStateEvent.class, GhostBlockRenderer::onExtractRenderState);
        ModEvents.addListener(RenderLevelStageEvent.AfterParticles.class, GhostBlockRenderer::onRenderLevelStage);
    }

    public static GhostRenderBehaviour getBehaviour(Item item)
    {
        return RENDER_BEHAVIOURS.getOrDefault(item, DEFAULT_BEHAVIOUR);
    }

    private static Minecraft mc()
    {
        return Minecraft.getInstance();
    }

    private static final class LayerBuffers implements BlockVertexConsumerProvider
    {
        private final RenderPipeline pipeline;
        private final int alpha;
        private final BufferBuilder[] builders = new BufferBuilder[SLOT_COUNT];
        private final VertexConsumer[] consumers = new VertexConsumer[SLOT_COUNT];

        private LayerBuffers(RenderPipeline pipeline, int alpha)
        {
            this.pipeline = pipeline;
            this.alpha = alpha;
        }

        @Override
        public VertexConsumer getBuffer(ChunkSectionLayer layer)
        {
            int slot = switch (layer)
            {
                case SOLID -> SLOT_SOLID;
                case CUTOUT, CUTOUT_MIPPED -> SLOT_CUTOUT;
                case TRANSLUCENT, TRIPWIRE -> SLOT_TRANSLUCENT;
            };
            VertexConsumer consumer = consumers[slot];
            if (consumer == null)
            {
                BufferBuilder builder = new BufferBuilder(BUFFER_BUILDERS[slot], pipeline.getVertexFormatMode(), pipeline.getVertexFormat());
                builders[slot] = builder;
                consumer = new GhostVertexConsumer(builder, alpha);
                consumers[slot] = consumer;
            }
            return consumer;
        }
    }

    private record GhostRenderState(BlockPos pos, BlockState state, Vector3fc offset, ModelData modelData) {}

    private GhostBlockRenderer() { }
}
