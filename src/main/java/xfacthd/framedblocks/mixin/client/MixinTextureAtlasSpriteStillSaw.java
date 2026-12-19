package xfacthd.framedblocks.mixin.client;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.Tickable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.client.util.StillSawSprite;

@Mixin(TextureAtlasSprite.class)
public abstract class MixinTextureAtlasSpriteStillSaw
{
    @Inject(method = "getAnimationTicker", at = @At("HEAD"), cancellable = true)
    private void framedblocks$stillSaw(CallbackInfoReturnable<Tickable> cir)
    {
        if (((TextureAtlasSprite) (Object) this).getName().equals(StillSawSprite.NAME))
        {
            cir.setReturnValue(null);
        }
    }
}
