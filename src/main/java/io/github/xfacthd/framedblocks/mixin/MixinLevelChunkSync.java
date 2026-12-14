package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.platform.util.BlockEntitySyncExtension;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Restores NeoForge's {@code BlockEntity#handleUpdateTag(ValueInput)} call for the block entity data which is sent along
 * with the chunk: vanilla calls {@code loadWithComponents()} from the lambda of the
 * {@code ClientboundLevelChunkPacketData.BlockEntityTagOutput} in {@code replaceWithPacketData()}.
 * <p>
 * The target is the synthetic lambda method (intermediary name, there is no mapped name for lambdas), it is the only
 * place in {@code LevelChunk} which calls {@code loadWithComponents()}
 */
@Mixin(LevelChunk.class)
public abstract class MixinLevelChunkSync
{
    @WrapOperation(
            method = "lambda$replaceWithPacketData$0",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/world/level/storage/ValueInput;)V"
            )
    )
    private void framedblocks$dispatchHandleUpdateTag(BlockEntity be, ValueInput input, Operation<Void> original)
    {
        if (be instanceof BlockEntitySyncExtension)
        {
            BlockEntitySyncExtension.handleUpdateTag(be, input);
        }
        else
        {
            original.call(be, input);
        }
    }
}
