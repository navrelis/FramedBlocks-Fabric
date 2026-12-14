package io.github.xfacthd.framedblocks.client.render.util;

import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import io.github.xfacthd.framedblocks.api.util.Utils;
import net.minecraft.client.renderer.RenderPipelines;

public final class FramedRenderPipelines
{
    public static final RenderPipeline LINES_NO_DEPTH = RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
            .withLocation(Utils.id("pipeline/lines_no_depth"))
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .build();
    public static final RenderPipeline DEBUG_QUADS_DEPTH = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withLocation(Utils.id("pipeline/debug_quads_depth"))
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();

    public static void register()
    {
        RenderPipelines.register(LINES_NO_DEPTH);
        RenderPipelines.register(DEBUG_QUADS_DEPTH);
    }

    private FramedRenderPipelines() { }
}
