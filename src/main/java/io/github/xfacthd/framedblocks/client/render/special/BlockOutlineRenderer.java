package io.github.xfacthd.framedblocks.client.render.special;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.xfacthd.framedblocks.FramedBlocks;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.block.IBlockType;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.render.outline.OutlineRenderer;
import io.github.xfacthd.framedblocks.api.render.outline.RegisterOutlineRenderersEvent;
import io.github.xfacthd.framedblocks.api.render.outline.SimpleOutlineRenderer;
import io.github.xfacthd.framedblocks.common.config.ClientConfig;
import io.github.xfacthd.framedblocks.common.config.DevToolsConfig;
import io.github.xfacthd.framedblocks.platform.client.event.ExtractBlockOutlineRenderStateEvent;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import io.github.xfacthd.framedblocks.platform.client.SubmitPhases;
import org.joml.Vector3f;
import java.util.function.Consumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class BlockOutlineRenderer
{
    private static final int DEFAULT_LINE_COLOR = ARGB.color(0x66, 0xFF000000);
    private static final Map<IBlockType, OutlineRenderer<?>> OUTLINE_RENDERERS = new IdentityHashMap<>();
    private static final Set<IBlockType> ERRORED_TYPES = new HashSet<>();

    public static void onRenderBlockHighlight(ExtractBlockOutlineRenderStateEvent event)
    {
        if (!ClientConfig.VIEW.useFancySelectionBoxes() && !DevToolsConfig.VIEW.isOcclusionShapeDebugRenderingEnabled())
        {
            return;
        }

        BlockHitResult result = event.getHitResult();
        ClientLevel level = Objects.requireNonNull(Minecraft.getInstance().level);
        BlockState state = level.getBlockState(result.getBlockPos());
        if (!(state.getBlock() instanceof IFramedBlock block))
        {
            return;
        }

        if (DevToolsConfig.VIEW.isOcclusionShapeDebugRenderingEnabled())
        {
            BlockState newState = state;
            if (newState.hasProperty(FramedProperties.SOLID))
            {
                newState = newState.setValue(FramedProperties.SOLID, true);
            }
            event.getLevelRenderState().blockOutlineRenderState = new BlockOutlineRenderState(
                    result.getBlockPos(),
                    event.isInTranslucentPass(),
                    event.isHighContrast(),
                    newState.getOcclusionShape()
            );
            event.setCanceled(true);
            return;
        }

        IBlockType type = block.getBlockType();
        if (type.hasSpecialOutline())
        {
            OutlineRenderer<Object> renderer = getRenderer(type);
            if (renderer == null)
            {
                if (ERRORED_TYPES.add(type))
                {
                    FramedBlocks.LOGGER.error("IBlockType '{}' requests custom outline rendering but no OutlineRender was registered!", type.getName());
                }
                return;
            }

            Object data = renderer.extractOutlineData(state, level, result.getBlockPos());
            if (data == null) return;

            Vec3 offset = Vec3.atLowerCornerOf(result.getBlockPos()).subtract(event.getCamera().position());
            boolean highContrast = event.isHighContrast();
            event.addCustomRenderer((renderState, collector, poseStack, _) ->
            {
                poseStack.pushPose();
                poseStack.translate(offset.x + .5, offset.y + .5, offset.z + .5);
                renderer.rotateMatrix(poseStack, state);
                poseStack.translate(-.5, -.5, -.5);

                float lineWidth = Minecraft.getInstance().getWindow().getAppropriateLineWidth();
                Consumer<OutlineRenderer.LineDrawer> lines = drawer -> renderer.draw(state, data, drawer);
                boolean translucent = renderState.isTranslucent();
                if (highContrast)
                {
                    submitLineDraw(collector, poseStack, RenderTypes.secondaryBlockOutline(), CommonColors.BLACK, 7F, translucent, lines);
                    submitLineDraw(collector, poseStack, RenderTypes.lines(), CommonColors.HIGH_CONTRAST_DIAMOND, lineWidth, translucent, lines);
                }
                else
                {
                    submitLineDraw(collector, poseStack, RenderTypes.lines(), DEFAULT_LINE_COLOR, lineWidth, translucent, lines);
                }

                poseStack.popPose();
                return true;
            });
        }
    }

    @Nullable
    @SuppressWarnings("unchecked")
    private static OutlineRenderer<Object> getRenderer(IBlockType type)
    {
        return (OutlineRenderer<Object>) OUTLINE_RENDERERS.get(type);
    }

    static void submitLineDraw(
            SubmitNodeCollector collector,
            PoseStack poseStack,
            RenderType renderType,
            int color,
            float lineWidth,
            boolean afterTerrain,
            Consumer<OutlineRenderer.LineDrawer> lines
    )
    {
        SubmitPhases.submitGeometry(collector, poseStack, renderType, afterTerrain,
                (pose, buffer) -> lines.accept(new LineDrawerImpl(pose, buffer, color, lineWidth)));
    }

    public static void init()
    {
        ModEvents.post(new RegisterOutlineRenderersEvent((type, renderer) ->
        {
            Preconditions.checkArgument(
                    type.hasSpecialOutline(),
                    "IBlockType %s doesn't return true from IBlockType#hasSpecialOutline()",
                    type
            );
            OUTLINE_RENDERERS.put(type, renderer);
        }));
    }

    public static boolean hasOutlineRenderer(IBlockType type)
    {
        return OUTLINE_RENDERERS.containsKey(type);
    }

    private record LineDrawerImpl(PoseStack.Pose pose, VertexConsumer buffer, int lineColor, float lineWidth, Vector3f normal)
            implements SimpleOutlineRenderer.LineDrawer
    {
        private static final int LINE_STRIDE = 6;
        private static final String STRIDE_ERROR = "Packed vertex array size must be multiple of " + LINE_STRIDE;

        LineDrawerImpl(PoseStack.Pose pose, VertexConsumer buffer, int lineColor, float lineWidth)
        {
            this(pose, buffer, lineColor, lineWidth, new Vector3f());
        }

        @Override
        public void drawLine(float x1, float y1, float z1, float x2, float y2, float z2)
        {
            normal.set(x2 - x1, y2 - y1, z2 - z1).normalize();

            buffer.addVertex(pose, x1, y1, z1).setColor(lineColor).setNormal(pose, normal).setLineWidth(lineWidth);
            buffer.addVertex(pose, x2, y2, z2).setColor(lineColor).setNormal(pose, normal).setLineWidth(lineWidth);
        }

        @Override
        public void drawLines(float[] vertices)
        {
            Preconditions.checkArgument(vertices.length % LINE_STRIDE == 0, STRIDE_ERROR);

            for (int i = 0; i < vertices.length; i += LINE_STRIDE)
            {
                drawLine(vertices[i], vertices[i + 1], vertices[i + 2], vertices[i + 3], vertices[i + 4], vertices[i + 5]);
            }
        }
    }

    private BlockOutlineRenderer() { }
}
