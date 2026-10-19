package io.github.xfacthd.framedblocks.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.common.item.FramedToolItem;
import io.github.xfacthd.framedblocks.common.util.EventHandler;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Client counterpart of {@link io.github.xfacthd.framedblocks.mixin.MixinServerPlayerGameMode}: NeoForge fires the
 * same {@code RightClickBlock} event and sneak bypass check in {@code MultiPlayerGameMode#performUseItemOn()}, the
 * client has to take the same decisions to predict the result of the server
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MixinMultiPlayerGameMode
{
    @WrapOperation(
            method = "performUseItemOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSecondaryUseActive()Z")
    )
    private boolean framedblocks$handleSneakBypassAndBrush(
            LocalPlayer player,
            Operation<Boolean> original,
            @Local(argsOnly = true) InteractionHand hand,
            @Local(argsOnly = true) BlockHitResult hit
    )
    {
        if (!original.call(player))
        {
            return false;
        }
        return !FramedToolItem.doItemsBypassSneak(player, player.level(), hit.getBlockPos()) &&
                !EventHandler.isBrushUsedOnFramedBlock(player.getItemInHand(hand), player.level(), hit.getBlockPos());
    }

    @WrapOperation(
            method = "performUseItemOn",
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
