package io.github.xfacthd.framedblocks.client.render.special;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.xfacthd.framedblocks.api.util.ClientUtils;
import io.github.xfacthd.framedblocks.common.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.OverlayTexture;

abstract sealed class GhostBlockRenderConfig
{
    private static final GhostBlockRenderConfig DEFAULT = new Default();
    private static final GhostBlockRenderConfig FALLBACK = new Fallback();

    static GhostBlockRenderConfig get()
    {
        return ClientConfig.VIEW.useAltGhostRenderer() ? FALLBACK : DEFAULT;
    }

    void setupSamplers(RenderPass renderPass)
    {
        renderPass.bindSampler(
                "Sampler0",
                Minecraft.getInstance().getTextureManager().getTexture(ClientUtils.BLOCK_ATLAS).getTextureView()
        );
        renderPass.bindSampler(
                "Sampler2",
                Minecraft.getInstance().gameRenderer.lightTexture().getTextureView()
        );
    }

    abstract RenderPipeline getPipeline();

    abstract RenderTarget getRenderTarget();

    private static final class Default extends GhostBlockRenderConfig
    {
        @Override
        RenderPipeline getPipeline()
        {
            return RenderPipelines.TRANSLUCENT_MOVING_BLOCK;
        }

        @Override
        RenderTarget getRenderTarget()
        {
            RenderTarget particlesTarget = Minecraft.getInstance().levelRenderer.getParticlesTarget();
            return particlesTarget != null ? particlesTarget : Minecraft.getInstance().getMainRenderTarget();
        }
    }

    private static final class Fallback extends GhostBlockRenderConfig
    {
        @Override
        void setupSamplers(RenderPass renderPass)
        {
            super.setupSamplers(renderPass);
            OverlayTexture overlay = Minecraft.getInstance().gameRenderer.overlayTexture();
            overlay.setupOverlayColor();
            renderPass.bindSampler("Sampler1", RenderSystem.getShaderTexture(1));
            overlay.teardownOverlayColor();
        }

        @Override
        RenderPipeline getPipeline()
        {
            return RenderPipelines.ITEM_ENTITY_TRANSLUCENT_CULL;
        }

        @Override
        RenderTarget getRenderTarget()
        {
            RenderTarget itemEntityTarget = Minecraft.getInstance().levelRenderer.getItemEntityTarget();
            return itemEntityTarget != null ? itemEntityTarget : Minecraft.getInstance().getMainRenderTarget();
        }
    }
}
