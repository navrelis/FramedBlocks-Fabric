package io.github.xfacthd.framedblocks.platform.net;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

/**
 * Stand-in for NeoForge's {@code PacketDistributor}
 * <p>
 * Owner: N-C2
 */
public final class PacketDistributor
{
    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload)
    {
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunk, CustomPacketPayload payload)
    {
        for (ServerPlayer player : PlayerLookup.tracking(level, chunk))
        {
            ServerPlayNetworking.send(player, payload);
        }
    }

    private PacketDistributor() { }
}
