package xfacthd.framedblocks.mixin;

import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.common.FBContent;

/**
 * Restricts setting the data of framed signs from items to operators, like for vanilla signs
 */
@Mixin(BlockEntityType.class)
public class MixinBlockEntityType
{
    @Inject(method = "onlyOpCanSetNbt", at = @At("HEAD"), cancellable = true)
    private void framedblocks$opOnlyFramedSigns(CallbackInfoReturnable<Boolean> cir)
    {
        Object self = this;
        if (self == FBContent.BE_TYPE_FRAMED_SIGN.value() || self == FBContent.BE_TYPE_FRAMED_HANGING_SIGN.value())
        {
            cir.setReturnValue(true);
        }
    }
}
