package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

/**
 * Stand-in for the NeoForge patch to {@link BlockItem#place(BlockPlaceContext)} which asks the item for the place
 * sound with the full placement context ({@code BlockItem#getPlaceSound(BlockState, Level, BlockPos, Player)}).
 * Framed block items use it to silence the vanilla place sound and play the camo sound instead (see
 * {@link io.github.xfacthd.framedblocks.api.block.item.IFramedBlockItem#getCamoPlaceSound})
 */
@Mixin(BlockItem.class)
public class MixinBlockItem
{
    @WrapOperation(
            method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/sounds/BlockSoundSet;)Lnet/minecraft/core/Holder;"
            )
    )
    private Holder<SoundEvent> framedblocks$getPositionalPlaceSound(
            BlockItem self, BlockSoundSet soundSet, Operation<Holder<SoundEvent>> original, @Local(argsOnly = true) BlockPlaceContext context
    )
    {
        return BlockHooks.getPlaceSound(
                self,
                context.getLevel().getBlockState(context.getClickedPos()),
                context.getLevel(),
                context.getClickedPos(),
                context.getPlayer(),
                (s, l, p, e) -> original.call(self, soundSet)
        );
    }
}
