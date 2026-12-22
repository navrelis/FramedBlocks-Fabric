package io.github.xfacthd.framedblocks.mixin.client.effects;

import io.github.xfacthd.framedblocks.platform.client.ClientBlockEffects;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replacement for NeoForge's {@code IClientBlockExtensions#addHitEffects()} and {@code #addDestroyEffects()}:
 * the crack and destroy particles are spawned by {@link ParticleEngine}
 */
@Mixin(ParticleEngine.class)
public abstract class MixinParticleEngineBlockEffects
{
    @Shadow
    protected ClientLevel level;

    @Inject(method = "crack", at = @At("HEAD"), cancellable = true)
    private void framedblocks$handleHitEffects(BlockPos pos, Direction side, CallbackInfo ci)
    {
        ClientLevel self = level;
        BlockState state = self.getBlockState(pos);
        if (!state.isAir())
        {
            // The vanilla method is not handed the original hit result, synthesize one with the same position and side
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), side, pos, false);
            if (ClientBlockEffects.of(state).addHitEffects(state, self, hit, (ParticleEngine) (Object) this))
            {
                ci.cancel();
            }
        }
    }

    @Inject(method = "destroy", at = @At("HEAD"), cancellable = true)
    private void framedblocks$handleDestroyEffects(BlockPos pos, BlockState state, CallbackInfo ci)
    {
        if (!state.isAir() && ClientBlockEffects.of(state).addDestroyEffects(state, level, pos, (ParticleEngine) (Object) this))
        {
            ci.cancel();
        }
    }
}
