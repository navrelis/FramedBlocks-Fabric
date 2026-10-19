package io.github.xfacthd.framedblocks.mixin.client.effects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.platform.client.ClientBlockEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Replacement for NeoForge's {@code IClientBlockExtensions#playHitSound()}, hooks the periodic sound played
 * while a block is being broken
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MixinMultiPlayerGameModeHitSound
{
    @WrapOperation(
            method = "continueDestroyBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/sounds/SoundManager;play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;"
            )
    )
    private SoundEngine.PlayResult framedblocks$handleHitSound(
            SoundManager soundManager,
            SoundInstance sound,
            Operation<SoundEngine.PlayResult> original,
            @Local(argsOnly = true) BlockPos pos,
            @Local(argsOnly = true) Direction face
    )
    {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null)
        {
            BlockState state = level.getBlockState(pos);
            if (ClientBlockEffects.of(state).playHitSound(state, level, pos, face, soundManager))
            {
                return SoundEngine.PlayResult.NOT_STARTED;
            }
        }
        return original.call(soundManager, sound);
    }
}
