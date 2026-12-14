package io.github.xfacthd.framedblocks.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Stand-in for NeoForge's submission into explicit render phases
 */
public final class SubmitPhases
{
    /**
     * Submits custom geometry either along with the vanilla shape outlines or after the translucent terrain
     */
    public static void submitGeometry(
            SubmitNodeCollector collector,
            PoseStack poseStack,
            RenderType renderType,
            boolean afterTerrain,
            SubmitNodeCollector.CustomGeometryRenderer renderer
    )
    {
        if (collector instanceof SubmitNodeStorage storage)
        {
            CustomFeatureRenderer.Submit submit = new CustomFeatureRenderer.Submit(poseStack.last().copy(), renderType, renderer);
            (afterTerrain ? storage.order(0).afterTerrain : storage.order(0).shapeOutlines).submit(submit);
        }
        else
        {
            collector.submitCustomGeometry(poseStack, renderType, renderer);
        }
    }

    private SubmitPhases() { }
}
