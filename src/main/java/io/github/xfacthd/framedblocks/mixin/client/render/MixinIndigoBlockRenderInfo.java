package io.github.xfacthd.framedblocks.mixin.client.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.platform.model.FaceCullingHooks;
import net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Replaces NeoForge's {@code hidesNeighborFace()} hook in the face culling of Indigo (the default Fabric renderer).
 * Indigo is part of Fabric API and also present (but inactive) when another renderer is installed
 */
@Mixin(AltModelBlockRendererImpl.class)
public abstract class MixinIndigoBlockRenderInfo
{
    @Shadow(remap = false)
    private BlockAndTintGetter level;
    @Shadow(remap = false)
    private BlockPos pos;

    @WrapOperation(
            method = "shouldCullFace",
            remap = false,
            require = 0,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
                    remap = true
            )
    )
    private boolean framedblocks$handleNeighborFaceHiding(BlockState state, BlockState adjState, Direction face, Operation<Boolean> original)
    {
        return original.call(state, adjState, face) &&
               !FaceCullingHooks.hidesNeighborFace(level, state, adjState, pos.relative(face), face);
    }
}
