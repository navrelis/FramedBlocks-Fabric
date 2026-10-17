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
     */
    public static RenderType getEntityRenderType(ChunkSectionLayer layer)
    {
        // TODO N-B1: verify against NeoForge's mapping
        return switch (layer)
        {
            case SOLID -> Sheets.solidBlockSheet();
            case CUTOUT -> Sheets.cutoutBlockSheet();
            case TRANSLUCENT, TRIPWIRE -> Sheets.translucentItemSheet();
        };
    }

    private RenderTypeHelper() { }
}
