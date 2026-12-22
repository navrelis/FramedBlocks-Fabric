package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to the beam scan in {@link BeaconBlockEntity#tick} which asks every block in the
 * way of the beam for a colour multiplier ({@code IBlockExtension#getBeaconColorMultiplier()}) instead of only
 * accepting {@code BeaconBeamBlock}s.
 * <p>
 * Vanilla checks for a {@code BeaconBeamBlock} and then uses {@code getColor()}. A framed
 * block which tints the beam is presented as white stained glass to the scan, the colour of the dye is replaced with
 * the one provided by the block afterwards. All other blocks keep running the unmodified vanilla code
 */
@Mixin(BeaconBlockEntity.class)
public class MixinBeaconBlockEntity
{
    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
            )
    )
    private static BlockState framedblocks$presentTintingBlockAsBeamBlock(
            Level level,
            BlockPos pos,
            Operation<BlockState> original,
            @Local(argsOnly = true) BlockPos beaconPos,
            @Share("framedblocks$beamTint") LocalRef<Integer> tint
    )
    {
        BlockState state = original.call(level, pos);
        tint.set(null);
        if (state.getBlock() instanceof IFramedBlock)
        {
            Integer color = BlockHooks.getBeaconColorMultiplier(state, level, pos, beaconPos);
            if (color != null)
            {
                tint.set(color);
                return Blocks.STAINED_GLASS.pick(DyeColor.WHITE).defaultBlockState();
            }
        }
        return state;
    }

    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BeaconBeamBlock;getColor()I")
    )
    private static int framedblocks$substituteBeamTint(
            net.minecraft.world.level.block.BeaconBeamBlock color, Operation<Integer> original, @Share("framedblocks$beamTint") LocalRef<Integer> tint
    )
    {
        Integer override = tint.get();
        if (override != null)
        {
            return override;
        }
        return original.call(color);
    }
}
