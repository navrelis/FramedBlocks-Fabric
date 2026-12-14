package io.github.xfacthd.framedblocks.mixin.client.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.platform.model.FaceCullingHooks;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Replaces NeoForge's {@code hidesNeighborFace()} hook in the vanilla block renderer (used when no FRAPI renderer
 * takes over the tessellation)
 */
@Mixin(ModelBlockRenderer.class)
public abstract class MixinModelBlockRenderer
{
    @WrapOperation(
            method = "shouldRenderFace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"
            )
    )
    private static boolean framedblocks$handleNeighborFaceHiding(
            BlockState state,
            BlockState adjState,
            Direction face,
            Operation<Boolean> original,
            @Local(argsOnly = true) BlockAndTintGetter level,
            @Local(argsOnly = true) BlockPos adjPos
    )
    {
        return original.call(state, adjState, face) && !FaceCullingHooks.hidesNeighborFace(level, state, adjState, adjPos, face);
    }
}
