package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stand-in for the NeoForge patches to {@link LivingEntity} which delegate to the position sensitive
 * {@code IBlockExtension} hooks: friction of the block below, fall sound, landing particles and climbing.
 * Only blocks implementing {@link IFramedBlock} are diverted, all other blocks keep running the unmodified vanilla code
 */
@Mixin(LivingEntity.class)
public class MixinLivingEntity
{
    @WrapOperation(
            method = "travelInAir",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F")
    )
    private float framedblocks$getPositionalFriction(Block block, Operation<Float> original)
    {
        return BlockHooks.getFrictionBelow((LivingEntity) (Object) this, block, original.call(block));
    }

    /**
     * Vanilla plays the fall sound of the block at the feet inline, NeoForge delegates to the block. The lookup of the
     * position is the same as in vanilla and only done again to avoid capturing locals
     */
    @Inject(method = "playBlockFallSound", at = @At("HEAD"), cancellable = true)
    private void framedblocks$playPositionalFallSound(CallbackInfo ci)
    {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.isSilent())
        {
            return;
        }

        BlockPos pos = new BlockPos(Mth.floor(self.getX()), Mth.floor(self.getY() - 0.2F), Mth.floor(self.getZ()));
        BlockState state = self.level().getBlockState(pos);
        if (state.getBlock() instanceof IFramedBlock)
        {
            BlockHooks.playFallSound(state, self.level(), pos, self);
            ci.cancel();
        }
    }

    @WrapOperation(
            method = "checkFallDamage",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"
            )
    )
    private int framedblocks$handlePositionalLandingEffects(
            ServerLevel level,
            ParticleOptions options,
            double x,
            double y,
            double z,
            int count,
            double dx,
            double dy,
            double dz,
            double speed,
            Operation<Integer> original,
            @Local(argsOnly = true) BlockState state,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            if (BlockHooks.addLandingEffects(state, level, pos, state, (LivingEntity) (Object) this, count))
            {
                return 0;
            }
        }
        return original.call(level, options, x, y, z, count, dx, dy, dz, speed);
    }

    /**
     * Vanilla only knows the {@code minecraft:climbable} block tag, NeoForge asks the block at the entity's position
     * ({@code IBlockExtension#isLadder()}). Added as an alternative to the tag check, the check against the tag of
     * blocks which can be glided through is left alone
     */
    @WrapOperation(
            method = "onClimbable",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z")
    )
    private boolean framedblocks$handlePositionalLadder(BlockState state, TagKey<Block> tag, Operation<Boolean> original)
    {
        boolean climbable = original.call(state, tag);
        if (!climbable && tag == BlockTags.CLIMBABLE && state.getBlock() instanceof IFramedBlock)
        {
            LivingEntity self = (LivingEntity) (Object) this;
            return BlockHooks.isLadder(state, self.level(), self.blockPosition(), self);
        }
        return climbable;
    }

    /**
     * NeoForge lets the block below an open trapdoor decide whether the trapdoor is climbable
     * ({@code IBlockExtension#makesOpenTrapdoorAboveClimbable()}), vanilla only accepts ladders with matching facing
     */
    @ModifyReturnValue(method = "trapdoorUsableAsLadder", at = @At("RETURN"))
    private boolean framedblocks$handleTrapdoorAboveFramedClimbable(
            boolean usable, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) BlockState trapdoorState
    )
    {
        if (!usable && trapdoorState.getValue(TrapDoorBlock.OPEN))
        {
            Level level = ((LivingEntity) (Object) this).level();
            BlockPos belowPos = pos.below();
            BlockState belowState = level.getBlockState(belowPos);
            if (belowState.getBlock() instanceof IFramedBlock)
            {
                return BlockHooks.makesOpenTrapdoorAboveClimbable(belowState, level, belowPos, trapdoorState);
            }
        }
        return usable;
    }
}
