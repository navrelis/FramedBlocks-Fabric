package io.github.xfacthd.framedblocks.mixin.client.effects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.platform.client.ClientBlockEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replacement for NeoForge's {@code IClientBlockExtensions#addHitEffects()}, {@code #addDestroyEffects()} and
 * {@code #playHitSound()}:
 * since 1.21.9 the crack and destroy particles are spawned by {@link ClientLevel} instead of {@code ParticleEngine}
 */
@Mixin(ClientLevel.class)
public abstract class MixinClientLevelBlockEffects
{
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private void playBreakingSound(BlockPos pos, BlockState state) { }

    @Inject(method = "addBreakingBlockEffects", at = @At("HEAD"), cancellable = true)
    private void framedblocks$handleHitEffects(BlockPos pos, Direction side, boolean playSound, CallbackInfo ci)
    {
        ClientLevel self = (ClientLevel) (Object) this;
        BlockState state = self.getBlockState(pos);
        if (!state.isAir())
        {
            // The vanilla method is not handed the original hit result, synthesize one with the same position and side
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), side, pos, false);
            if (ClientBlockEffects.of(state).addHitEffects(state, self, hit, minecraft.particleEngine))
            {
                if (playSound && !framedblocks$playHitSound(pos, state, side))
                {
                    playBreakingSound(pos, state);
                }
                ci.cancel();
            }
        }
    }

    @WrapOperation(
            method = "addBreakingBlockEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;playBreakingSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"
            )
    )
    private void framedblocks$handleHitSound(
            ClientLevel level,
            BlockPos pos,
            BlockState state,
            Operation<Void> original,
            @Local(argsOnly = true) Direction side
    )
    {
        if (!framedblocks$playHitSound(pos, state, side))
        {
            original.call(level, pos, state);
        }
    }

    @Unique
    private boolean framedblocks$playHitSound(BlockPos pos, BlockState state, Direction side)
    {
        return ClientBlockEffects.of(state).playHitSound(state, (ClientLevel) (Object) this, pos, side, minecraft.getSoundManager());
    }

    @Inject(method = "addDestroyBlockEffect", at = @At("HEAD"), cancellable = true)
    private void framedblocks$handleDestroyEffects(BlockPos pos, BlockState state, CallbackInfo ci)
    {
        if (!state.isAir() && ClientBlockEffects.of(state).addDestroyEffects(state, (ClientLevel) (Object) this, pos, minecraft.particleEngine))
        {
            ci.cancel();
        }
    }
}
