package xfacthd.framedblocks.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xfacthd.framedblocks.client.util.ExternalFaceHiding;

/**
 * {@code Block.shouldRenderFace()} has no level context, its callers are wrapped instead
 */
@Mixin(ModelBlockRenderer.class)
public class MixinBlockFaceHiding
{
    @WrapOperation(
            method = { "tesselateWithAO", "tesselateWithoutAO" },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"
            )
    )
    private boolean framedblocks$handleExternalFaceHiding(
            BlockState state,
            BlockState adjState,
            Direction face,
            Operation<Boolean> original,
            @Local(argsOnly = true) BlockAndTintGetter level,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        return original.call(state, adjState, face) && !ExternalFaceHiding.isHidden(level, pos, state, adjState, face);
    }
}
