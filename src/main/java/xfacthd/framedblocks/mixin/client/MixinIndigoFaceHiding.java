package xfacthd.framedblocks.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import xfacthd.framedblocks.client.util.ExternalFaceHiding;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.BlockRenderInfo")
public class MixinIndigoFaceHiding
{
    @Shadow(remap = false)
    public BlockAndTintGetter blockView;
    @Shadow(remap = false)
    public BlockPos blockPos;

    @WrapOperation(
            method = "shouldDrawSide",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
                    remap = true
            ),
            remap = false
    )
    private boolean framedblocks$handleExternalFaceHiding(
            BlockState state, BlockState adjState, Direction face, Operation<Boolean> original
    )
    {
        return original.call(state, adjState, face) && !ExternalFaceHiding.isHidden(blockView, blockPos, state, adjState, face);
    }
}
