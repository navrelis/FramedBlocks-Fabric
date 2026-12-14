package io.github.xfacthd.framedblocks.platform.model;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.RenderType;

/**
 * Stand-in for NeoForge's {@code RenderTypeHelper}
 * <p>
 * Owner: N-B1
 */
public final class RenderTypeHelper
{
    /**
     * {@return the entity render type to use for rendering quads of a block model of the given chunk layer outside of a chunk}
     * Same mapping as vanilla's {@code ItemBlockRenderTypes#getRenderType(BlockState)} and NeoForge's helper:
     * translucent layers use the translucent block-item sheet, everything else the cutout block sheet
     */
    public static RenderType getEntityRenderType(RenderType layer)
    {
        boolean translucent = layer == RenderType.translucent() || layer == RenderType.tripwire();
        return translucent ? Sheets.translucentItemSheet() : Sheets.cutoutBlockSheet();
    }

    private RenderTypeHelper() { }
}
