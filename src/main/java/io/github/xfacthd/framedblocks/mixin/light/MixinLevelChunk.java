package io.github.xfacthd.framedblocks.mixin.light;

import io.github.xfacthd.framedblocks.platform.light.AuxLight;
import io.github.xfacthd.framedblocks.platform.light.AuxLightHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunk.class)
public abstract class MixinLevelChunk
{
    /**
     * Promotion of a generated or upgraded proto chunk, the chunk is not yet visible to other threads
     */
    @Inject(
            method = "<init>(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ProtoChunk;Lnet/minecraft/world/level/chunk/LevelChunk$PostLoadProcessor;)V",
            at = @At("TAIL")
    )
    private void framedblocks$copyAuxLightFromProtoChunk(ServerLevel level, ProtoChunk chunk, LevelChunk.PostLoadProcessor postLoad, CallbackInfo ci)
    {
        ((AuxLightHolder) this).framedblocks$setAuxLight(((AuxLightHolder) chunk).framedblocks$getAuxLight());
    }

    /**
     * Stands in for NeoForge's removal of the auxiliary light in this method: covers breaking and replacing the block
     */
    @Inject(method = "removeBlockEntity", at = @At("TAIL"))
    private void framedblocks$removeAuxLight(BlockPos pos, CallbackInfo ci)
    {
        AuxLight.set((LevelChunk) (Object) this, pos, 0);
    }

    /**
     * Stands in for NeoForge's removal of the auxiliary light when a block entity is replaced by another instance at
     * the same position, the new block entity stores its own emission when it is loaded
     */
    @Inject(
            method = "setBlockEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;setRemoved()V", shift = At.Shift.AFTER)
    )
    private void framedblocks$removeAuxLightOfReplacedBlockEntity(BlockEntity blockEntity, CallbackInfo ci)
    {
        AuxLight.set((LevelChunk) (Object) this, blockEntity.getBlockPos(), 0);
    }

    /**
     * Server side: the block entities are authoritative, the persisted emissions are only needed to light the chunk
     * before its block entities exist. Any mismatch (e.g. block entities placed by structure templates during world
     * generation) is fixed here and the light re-checked at the affected positions
     */
    @Inject(method = "registerAllBlockEntitiesAfterLevelLoad", at = @At("TAIL"))
    private void framedblocks$rebuildAuxLightAfterLoad(CallbackInfo ci)
    {
        AuxLight.rebuild((LevelChunk) (Object) this, true);
    }

    /**
     * Client side: the chunk is not yet reachable through the level while its block entities are read from the
     * chunk packet, the emissions are therefore collected once all block entities are present. No light re-check
     * is needed as the server sends the computed light data alongside the chunk
     */
    @Inject(method = "replaceWithPacketData", at = @At("TAIL"))
    private void framedblocks$rebuildAuxLightFromPacket(CallbackInfo ci)
    {
        AuxLight.rebuild((LevelChunk) (Object) this, false);
    }
}
