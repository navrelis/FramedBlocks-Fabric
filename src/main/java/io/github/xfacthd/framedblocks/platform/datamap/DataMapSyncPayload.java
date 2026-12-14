package io.github.xfacthd.framedblocks.platform.datamap;

import io.github.xfacthd.framedblocks.api.util.Utils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Clientbound payload carrying all synced data maps, encoded with the network codec of each {@link DataMapType}.
 * Sent to every remote player when joining and after every data pack reload
 * <p>
 * Owner: N-C2
 */
public record DataMapSyncPayload(Map<ResourceLocation, Map<ResourceLocation, Tag>> maps) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<DataMapSyncPayload> TYPE = Utils.payloadType("sync_data_maps");
    public static final StreamCodec<FriendlyByteBuf, DataMapSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.map(
                    LinkedHashMap::new,
                    ResourceLocation.STREAM_CODEC,
                    ByteBufCodecs.map(LinkedHashMap::new, ResourceLocation.STREAM_CODEC, ByteBufCodecs.TRUSTED_TAG)
            ),
            DataMapSyncPayload::maps,
            DataMapSyncPayload::new
    );

    @Override
    public CustomPacketPayload.Type<DataMapSyncPayload> type()
    {
        return TYPE;
    }
}
