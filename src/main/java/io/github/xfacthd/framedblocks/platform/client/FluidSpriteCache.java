package io.github.xfacthd.framedblocks.platform.client;

import io.github.xfacthd.framedblocks.api.util.ClientUtils;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/**
 * Stand-in for NeoForge's {@code FluidSpriteCache}: provides access to block atlas sprites by name
 * <p>
 * Owner: N-B3
 */
public final class FluidSpriteCache
{
    public static TextureAtlasSprite getSprite(ResourceLocation id)
    {
        return ClientUtils.getBlockSprite(id);
    }

    private FluidSpriteCache() { }
}
