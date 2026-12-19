package xfacthd.framedblocks.mixin.client;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.client.util.StillSawSprite;

/**
 * Minecraft 1.19.2 has no atlas sources to cut a single frame out of an animated texture. The still saw sprite is read
 * from vanilla's animated saw texture instead, {@link MixinTextureAtlasSpriteStillSaw} keeps it from animating
 */
@Mixin(TextureAtlas.class)
public abstract class MixinTextureAtlasStillSaw
{
    @Inject(method = "getResourceLocation", at = @At("HEAD"), cancellable = true)
    private void framedblocks$stillSaw(ResourceLocation sprite, CallbackInfoReturnable<ResourceLocation> cir)
    {
        if (sprite.equals(StillSawSprite.NAME))
        {
            cir.setReturnValue(StillSawSprite.TEXTURE);
        }
    }
}
