package io.github.xfacthd.framedblocks.mixin.client.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.platform.model.FaceCullingHooks;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Replaces NeoForge's {@code shouldDisplayFluidOverlay()} hook. The side texture of water is the overlay texture if the
 * neighbor is a glass-like block (vanilla {@code HalfTransparentBlock}/{@code LeavesBlock} check, Fabric's
 * {@code FluidRenderHandlerRegistry#isBlockTransparent()}); framed blocks requesting the overlay are presented as glass
 * to that check. The wrapped call is the neighbor lookup feeding the check (eighth {@code getBlockState()} call of
 * {@code tesselate()}: six neighbors, the occlusion test of the side, the overlay test)
 */
@Mixin(LiquidBlockRenderer.class)
public abstract class MixinLiquidBlockRenderer
{
    @WrapOperation(
            method = "tesselate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/BlockAndTintGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
                    ordinal = 7
            )
    )
    private BlockState framedblocks$handlePositionalFluidOverlay(
            BlockAndTintGetter level,
            BlockPos pos,
            Operation<BlockState> original,
            @Local(argsOnly = true) FluidState fluid
    )
    {
        BlockState state = original.call(level, pos);
        return FaceCullingHooks.getFluidOverlayTestState(state, level, pos, fluid);
    }
}
