package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The player is the only vanilla entity which plays the muffled and combined step sounds (underwater, and when
 * walking through blocks which have their own step sound on top of the block below, i.e. snow layers).
 * Vanilla passes no position to these methods, NeoForge added the positions and delegates to
 * {@code IBlockExtension#playStepSound()}. The calls in {@code Player#playStepSound()} are diverted when any of the
 * blocks involved is framed, the positions are those NeoForge passes: the player's block position
 * ({@code pos}) for the muffled sound and the secondary state, and {@code pos.above()} for the primary state of the
 * combination (the only case in which vanilla picks a primary position different from {@code pos})
 */
@Mixin(Player.class)
public class MixinPlayer
{
    @WrapOperation(
            method = "playStepSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;playMuffledStepSound(Lnet/minecraft/world/level/block/state/BlockState;)V"
            )
    )
    private void framedblocks$playPositionalMuffledStepSound(
            Player self,
            BlockState state,
            Operation<Void> original,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            BlockHooks.playStepSound(state, self.level(), pos, self, .05F, .8F);
            return;
        }
        original.call(self, state);
    }

    @WrapOperation(
            method = "playStepSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;playCombinationStepSounds(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V"
            )
    )
    private void framedblocks$playPositionalCombinationStepSounds(
            Player self,
            BlockState primaryState,
            BlockState secondaryState,
            Operation<Void> original,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (primaryState.getBlock() instanceof IFramedBlock || secondaryState.getBlock() instanceof IFramedBlock)
        {
            BlockHooks.playStepSound(primaryState, self.level(), pos.above(), self, .15F, 1F);
            BlockHooks.playStepSound(secondaryState, self.level(), pos, self, .05F, .8F);
            return;
        }
        original.call(self, primaryState, secondaryState);
    }
}
