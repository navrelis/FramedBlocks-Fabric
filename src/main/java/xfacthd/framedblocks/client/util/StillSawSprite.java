package xfacthd.framedblocks.client.util;

import net.minecraft.resources.ResourceLocation;
import xfacthd.framedblocks.api.util.Utils;

/**
 * The first frame of vanilla's stonecutter saw as a sprite of its own
 */
public final class StillSawSprite
{
    public static final ResourceLocation NAME = Utils.rl("block/stonecutter_saw_still");
    public static final ResourceLocation TEXTURE = new ResourceLocation("textures/block/stonecutter_saw.png");

    private StillSawSprite() { }
}
