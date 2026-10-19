package io.github.xfacthd.framedblocks.platform.model;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;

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
    public static RenderType getEntityRenderType(ChunkSectionLayer layer)
    {
        return switch (layer)
        {
            case SOLID, CUTOUT -> Sheets.cutoutBlockSheet();
            case TRANSLUCENT, TRIPWIRE -> Sheets.translucentBlockItemSheet();
        };
    }

    private RenderTypeHelper() { }
}
