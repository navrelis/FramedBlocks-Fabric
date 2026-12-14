package io.github.xfacthd.framedblocks.mixin.client.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.platform.model.FaceCullingHooks;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Replaces NeoForge's {@code shouldDisplayFluidOverlay()} hook. The side texture of water is the overlay texture if the
 * neighbor is a glass-like block (vanilla {@code HalfTransparentBlock}/{@code LeavesBlock} check); framed blocks
 * requesting the overlay are presented as glass to that check. The wrapped call is the block lookup feeding the check
 */
@Mixin(FluidRenderer.class)
public abstract class MixinLiquidBlockRenderer
{
    @WrapOperation(
            method = "tesselate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;"
            )
    )
    private Block framedblocks$handlePositionalFluidOverlay(
            BlockState state,
            Operation<Block> original,
            @Local(argsOnly = true) BlockAndTintGetter level,
            @Local(argsOnly = true) BlockPos pos,
            @Local(argsOnly = true) FluidState fluid,
            @Local Direction face
    )
    {
        return original.call(FaceCullingHooks.getFluidOverlayTestState(state, level, pos.relative(face), fluid));
    }
}
