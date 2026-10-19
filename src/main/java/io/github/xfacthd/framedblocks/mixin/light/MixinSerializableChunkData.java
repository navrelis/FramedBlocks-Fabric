package io.github.xfacthd.framedblocks.mixin.light;

import io.github.xfacthd.framedblocks.platform.light.AuxLight;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The emissions must be available when a stored chunk without valid light data is lit again, which happens long
 * before its block entities are created, so they are persisted with the chunk instead of only being rebuilt on load.
 * <p>
 * Saving: {@code copyOf()} runs on the server thread and snapshots the store, {@code write()} runs on an IO worker
 * and only writes the immutable snapshot. Loading: {@code parse()} keeps the serialized store, {@code read()} installs
 * it in the new chunk before the chunk is published. Same pattern as Fabric API's chunk attachment persistence
 */
@Mixin(SerializableChunkData.class)
public abstract class MixinSerializableChunkData
{
    // Set once before the record is handed to another thread, never modified afterwards
    @Unique
    @Nullable
    private CompoundTag framedblocks$auxLight;

    @Inject(method = "copyOf", at = @At("RETURN"))
    private static void framedblocks$snapshotAuxLight(ServerLevel level, ChunkAccess chunk, CallbackInfoReturnable<SerializableChunkData> cir)
    {
        ((MixinSerializableChunkData) (Object) cir.getReturnValue()).framedblocks$auxLight = AuxLight.snapshot(chunk);
    }

    @Inject(method = "write", at = @At("RETURN"))
    private void framedblocks$writeAuxLight(CallbackInfoReturnable<CompoundTag> cir)
    {
        AuxLight.writeSnapshot(cir.getReturnValue(), framedblocks$auxLight);
    }

    @Inject(method = "parse", at = @At("RETURN"))
    private static void framedblocks$parseAuxLight(
            LevelHeightAccessor heightAccessor,
            PalettedContainerFactory containerFactory,
            CompoundTag tag,
            CallbackInfoReturnable<SerializableChunkData> cir
    )
    {
        SerializableChunkData data = cir.getReturnValue();
        if (data != null)
        {
            ((MixinSerializableChunkData) (Object) data).framedblocks$auxLight = AuxLight.readSnapshot(tag);
        }
    }

    @Inject(method = "read", at = @At("RETURN"))
    private void framedblocks$readAuxLight(
            ServerLevel level, PoiManager poiManager, RegionStorageInfo storageInfo, ChunkPos pos, CallbackInfoReturnable<ProtoChunk> cir
    )
    {
        ProtoChunk chunk = cir.getReturnValue();
        if (chunk != null)
        {
            // For stored full chunks this is an ImposterProtoChunk, the store goes to the wrapped LevelChunk
            AuxLight.loadSnapshot(chunk, framedblocks$auxLight);
        }
    }
}
