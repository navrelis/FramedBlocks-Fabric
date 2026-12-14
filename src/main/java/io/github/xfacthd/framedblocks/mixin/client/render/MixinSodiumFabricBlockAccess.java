package io.github.xfacthd.framedblocks.mixin.client.render;

import io.github.xfacthd.framedblocks.platform.model.FaceCullingHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sodium's Fabric platform hooks return the vanilla behaviour for NeoForge's {@code hidesNeighborFace()} and
 * {@code shouldDisplayFluidOverlay()} block extensions, the framed block versions are plugged in here. Optional:
 * does nothing without Sodium (checked against the bytecode of Sodium 0.8.13, signatures unchanged in 0.6-0.8)
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.fabric.block.FabricBlockAccess", remap = false)
public abstract class MixinSodiumFabricBlockAccess
{
    @Inject(method = "shouldSkipRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void framedblocks$handleNeighborFaceHiding(
            BlockGetter level,
            BlockState selfState,
            BlockState otherState,
            BlockPos selfPos,
            BlockPos otherPos,
            Direction facing,
            CallbackInfoReturnable<Boolean> cir
    )
    {
        if (FaceCullingHooks.hidesNeighborFace(level, selfState, otherState, otherPos, facing))
        {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "shouldShowFluidOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private void framedblocks$handleFluidOverlay(
            BlockState adjState,
            BlockAndTintGetter level,
            BlockPos adjPos,
            FluidState fluid,
            CallbackInfoReturnable<Boolean> cir
    )
    {
        if (FaceCullingHooks.shouldDisplayFluidOverlay(adjState, level, adjPos, fluid))
        {
            cir.setReturnValue(true);
        }
    }
}
