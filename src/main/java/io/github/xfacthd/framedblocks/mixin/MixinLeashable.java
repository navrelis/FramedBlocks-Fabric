package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link Leashable#angularFriction(Entity)} which replaces the block-only
 * {@code Block#getFriction()} of the block below the leashed entity with the position and entity sensitive
 * {@code IBlockExtension#getFriction()}. Only framed blocks are diverted
 */
@Mixin(Leashable.class)
public interface MixinLeashable
{
    @WrapOperation(
            method = "angularFriction",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F")
    )
    private static float framedblocks$getPositionalFriction(
            Block block, Operation<Float> original, @Local(argsOnly = true) Entity entity
    )
    {
        return BlockHooks.getFrictionBelow(entity, block, original.call(block));
    }
}
