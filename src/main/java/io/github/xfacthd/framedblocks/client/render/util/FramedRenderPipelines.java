package io.github.xfacthd.framedblocks.client.render.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import io.github.xfacthd.framedblocks.api.util.Utils;
import net.minecraft.client.renderer.RenderPipelines;

public final class FramedRenderPipelines
{
    public static final RenderPipeline LINES_NO_DEPTH = RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
            .withLocation(Utils.id("pipeline/lines_no_depth"))
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .build();
    public static final RenderPipeline DEBUG_QUADS_DEPTH = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withLocation(Utils.id("pipeline/debug_quads_depth"))
            .withCull(false)
            .withDepthWrite(true)
            .build();

    public static void register()
    {
        RenderPipelines.register(LINES_NO_DEPTH);
        RenderPipelines.register(DEBUG_QUADS_DEPTH);
    }

    private FramedRenderPipelines() { }
}
