package io.github.xfacthd.framedblocks.mixin.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.platform.util.BlockEntitySyncExtension;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Restores NeoForge's {@code BlockEntity#onDataPacket(Connection, ValueInput)} call: vanilla applies the data of a
 * {@code ClientboundBlockEntityDataPacket} by calling {@code loadWithComponents()} from the lambda in
 * {@code handleBlockEntityData()}.
 * <p>
 * The target is the synthetic lambda method (intermediary name, there is no mapped name for lambdas)
 */
@Mixin(ClientPacketListener.class)
public abstract class MixinClientPacketListenerSync
{
    @Shadow
    public abstract Connection getConnection();

    @WrapOperation(
            method = "method_38542",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V"
            )
    )
    private void framedblocks$dispatchOnDataPacket(BlockEntity be, CompoundTag tag, HolderLookup.Provider provider, Operation<Void> original)
    {
        if (be instanceof BlockEntitySyncExtension)
        {
            BlockEntitySyncExtension.onDataPacket(be, getConnection(), tag, provider);
        }
        else
        {
            original.call(be, tag, provider);
        }
    }
}
