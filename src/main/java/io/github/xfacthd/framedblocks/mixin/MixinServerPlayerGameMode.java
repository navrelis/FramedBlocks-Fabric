package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.common.item.FramedToolItem;
import io.github.xfacthd.framedblocks.common.util.EventHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Reproduces the parts of NeoForge's {@code ServerPlayerGameMode#useItemOn()} patch which are used by FramedBlocks:
 * <ul>
 *     <li>{@code Item#doesSneakBypassUse()}: sneaking does not skip the block use if all held stacks bypass the rule</li>
 *     <li>{@code RightClickBlock#setUseBlock(TRUE)} / {@code setUseItem(FALSE)} for the brush on framed blocks: the
 *     block use is forced and {@code ItemStack#useOn()} is not called</li>
 * </ul>
 */
@Mixin(ServerPlayerGameMode.class)
public abstract class MixinServerPlayerGameMode
{
    @WrapOperation(
            method = "useItemOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSecondaryUseActive()Z")
    )
    private boolean framedblocks$handleSneakBypassAndBrush(
            ServerPlayer player,
            Operation<Boolean> original,
            @Local(argsOnly = true) Level level,
            @Local(argsOnly = true) InteractionHand hand,
            @Local(argsOnly = true) BlockHitResult hit
    )
    {
        if (!original.call(player))
        {
            return false;
        }
        return !FramedToolItem.doItemsBypassSneak(player, level, hit.getBlockPos()) &&
                !EventHandler.isBrushUsedOnFramedBlock(player.getItemInHand(hand), level, hit.getBlockPos());
    }

    @WrapOperation(
            method = "useItemOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"
            )
    )
    private InteractionResult framedblocks$suppressBrushItemUse(ItemStack stack, UseOnContext ctx, Operation<InteractionResult> original)
    {
        if (EventHandler.isBrushUsedOnFramedBlock(stack, ctx.getLevel(), ctx.getClickedPos()))
        {
            return InteractionResult.PASS;
        }
        return original.call(stack, ctx);
    }
}
