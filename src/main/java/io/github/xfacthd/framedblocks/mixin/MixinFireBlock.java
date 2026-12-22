package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.HolderSet;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patches to {@link FireBlock} which replace the block-only flammability checks with the
 * position and face sensitive {@code IBlockExtension#isFlammable()}, {@code #getFlammability()},
 * {@code #getFireSpreadSpeed()} and {@code #isFireSource()}. Only blocks implementing {@link IFramedBlock} are
 * diverted, all other blocks keep running the unmodified vanilla code.
 * <p>
 * Vanilla's {@code checkBurnOut()} does not know from which side the fire is burning the block (NeoForge added a
 * {@code Direction} parameter), the face is passed from {@code tick()} to {@code checkBurnOut()} through a thread local
 */
@Mixin(FireBlock.class)
public class MixinFireBlock
{
    @Unique
    private static final ThreadLocal<@Nullable Direction> FRAMEDBLOCKS$BURN_FACE = new ThreadLocal<>();

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FireBlock;checkBurnOut(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;ILnet/minecraft/util/RandomSource;I)V"
            )
    )
    private void framedblocks$captureBurnFace(
            FireBlock self,
            Level level,
            BlockPos targetPos,
            int chance,
            RandomSource random,
            int age,
            Operation<Void> original,
            @Local(argsOnly = true) BlockPos firePos
    )
    {
        // Face of the burning block which is touched by the fire, same as the direction NeoForge passes to checkBurnOut()
        Direction face = Direction.getApproximateNearest(
                firePos.getX() - targetPos.getX(), firePos.getY() - targetPos.getY(), firePos.getZ() - targetPos.getZ()
        );
        Direction prevFace = FRAMEDBLOCKS$BURN_FACE.get();
        FRAMEDBLOCKS$BURN_FACE.set(face);
        try
        {
            original.call(self, level, targetPos, chance, random, age);
        }
        finally
        {
            FRAMEDBLOCKS$BURN_FACE.set(prevFace);
        }
    }

    @WrapOperation(
            method = "checkBurnOut",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FireBlock;getBurnOdds(Lnet/minecraft/world/level/block/state/BlockState;)I"
            )
    )
    private int framedblocks$getPositionalBurnOdds(
            FireBlock self,
            BlockState state,
            Operation<Integer> original,
            @Local(argsOnly = true) Level level,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            Direction face = FRAMEDBLOCKS$BURN_FACE.get();
            return BlockHooks.getFlammability(state, level, pos, face != null ? face : Direction.UP);
        }
        return original.call(self, state);
    }

    @WrapOperation(
            method = "getIgniteOdds(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)I",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FireBlock;getIgniteOdds(Lnet/minecraft/world/level/block/state/BlockState;)I"
            )
    )
    private int framedblocks$getPositionalIgniteOdds(
            FireBlock self,
            BlockState state,
            Operation<Integer> original,
            @Local(argsOnly = true) LevelReader level,
            @Local(argsOnly = true) BlockPos pos,
            @Local Direction direction
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            return BlockHooks.getFireSpreadSpeed(state, level, pos.relative(direction), direction.getOpposite());
        }
        return original.call(self, state);
    }

    @WrapOperation(
            method = "getStateForPlacement(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FireBlock;canBurn(Lnet/minecraft/world/level/block/state/BlockState;)Z",
                    ordinal = 0
            )
    )
    private boolean framedblocks$canBurnBelowOnPlacement(
            FireBlock self,
            BlockState state,
            Operation<Boolean> original,
            @Local(argsOnly = true) BlockGetter level,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            return BlockHooks.isFlammable(state, level, pos.below(), Direction.UP);
        }
        return original.call(self, state);
    }

    @WrapOperation(
            method = "getStateForPlacement(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FireBlock;canBurn(Lnet/minecraft/world/level/block/state/BlockState;)Z",
                    ordinal = 1
            )
    )
    private boolean framedblocks$canBurnNeighborOnPlacement(
            FireBlock self,
            BlockState state,
            Operation<Boolean> original,
            @Local(argsOnly = true) BlockGetter level,
            @Local(argsOnly = true) BlockPos pos,
            @Local Direction direction
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            return BlockHooks.isFlammable(state, level, pos.relative(direction), direction.getOpposite());
        }
        return original.call(self, state);
    }

    @WrapOperation(
            method = "isValidFireLocation",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FireBlock;canBurn(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean framedblocks$canBurnNeighborInValidLocation(
            FireBlock self,
            BlockState state,
            Operation<Boolean> original,
            @Local(argsOnly = true) BlockGetter level,
            @Local(argsOnly = true) BlockPos pos,
            @Local Direction direction
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            return BlockHooks.isFlammable(state, level, pos.relative(direction), direction.getOpposite());
        }
        return original.call(self, state);
    }

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FireBlock;canBurn(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean framedblocks$canBurnBelowOnTick(
            FireBlock self,
            BlockState state,
            Operation<Boolean> original,
            @Local(argsOnly = true) ServerLevel level,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            return BlockHooks.isFlammable(state, level, pos.below(), Direction.UP);
        }
        return original.call(self, state);
    }

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/core/HolderSet;)Z"
            )
    )
    private boolean framedblocks$isFireSourceBelow(
            BlockState state,
            HolderSet<Block> tag,
            Operation<Boolean> original,
            @Local(argsOnly = true) ServerLevel level,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            return BlockHooks.isFireSource(state, level, pos.below(), Direction.UP);
        }
        return original.call(state, tag);
    }
}
