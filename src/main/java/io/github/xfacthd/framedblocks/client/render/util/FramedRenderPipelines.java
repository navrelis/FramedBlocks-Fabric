package io.github.xfacthd.framedblocks.client.render.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import org.jspecify.annotations.Nullable;

public final class FramedRenderPipelines
{
    private static final String DEBUG_QUADS_DEPTH_ID = "framedblocks_debug_quads_depth";
    private static final LineRenderPipelineVariant LINES_NO_DEPTH_VARIANT = new LineRenderPipelineVariant(
            "framedblocks_no_depth", ColorTargetState.DEFAULT, new DepthStencilState(CompareOp.ALWAYS_PASS, false), false
    );
    public static final RenderPipeline LINES_NO_DEPTH = RenderPipelines.lines(
            new RenderPipelines.LinesParameters(LINES_NO_DEPTH_VARIANT, null)
    );

    public static RenderPipeline debugQuadsDepth(@Nullable OitStage oitStage)
    {
        return RenderPipelines.dynamicPipeline(
                oitStage,
                DEBUG_QUADS_DEPTH_ID,
                stage ->
                {
                    RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                            .withFragmentShader("core/position_color")
                            .withVertexShader("core/position_color")
                            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                            .withCull(false)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS);
                    return RenderPipelines.finishDynamicPipeline(
                            builder,
                            DEBUG_QUADS_DEPTH_ID,
                            true,
                            stage,
                            nonOitBuilder -> nonOitBuilder.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    );
                }
        );
    }

    private FramedRenderPipelines() { }
}
