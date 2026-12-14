package io.github.xfacthd.framedblocks.platform.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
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
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(id);
    }

    private FluidSpriteCache() { }
}
