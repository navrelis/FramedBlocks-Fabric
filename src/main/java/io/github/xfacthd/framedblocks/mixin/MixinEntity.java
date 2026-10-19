package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stand-in for the NeoForge patches to {@link Entity} which delegate step sounds and sprint particles to
 * {@code IBlockExtension#playStepSound()} and {@code #addRunningEffects()}. Only blocks implementing
 * {@link IFramedBlock} are diverted, all other blocks keep running the unmodified vanilla code
 */
@Mixin(Entity.class)
public class MixinEntity
{
    @Inject(
            method = "playStepSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void framedblocks$playPositionalStepSound(BlockPos pos, BlockState state, CallbackInfo ci)
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            Entity self = (Entity) (Object) this;
            BlockHooks.playStepSound(state, self.level(), pos, self, .15F, 1F);
            ci.cancel();
        }
    }

    /**
     * Vanilla spawns the sprint particles unless the render shape of the block is invisible, NeoForge asks the block
     * first. Pretending an invisible render shape after the block spawned its own particles skips the vanilla ones
     */
    @WrapOperation(
            method = "spawnSprintParticle",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;"
            )
    )
    private RenderShape framedblocks$addPositionalRunningEffects(BlockState state, Operation<RenderShape> original)
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            Entity self = (Entity) (Object) this;
            if (BlockHooks.addRunningEffects(state, self.level(), self.getOnPosLegacy(), self))
            {
                return RenderShape.INVISIBLE;
            }
        }
        return original.call(state);
    }
}
