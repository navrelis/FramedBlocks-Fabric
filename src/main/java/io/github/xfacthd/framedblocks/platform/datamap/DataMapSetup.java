package io.github.xfacthd.framedblocks.platform.datamap;

import com.mojang.logging.LogUtils;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.Platform;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Entry point of the data map lane, called from {@code FramedBlocks#onInitialize()}. Wires up the data map machinery
 * (see {@link DataMapManager}):
 * <ul>
 *     <li>The data map types are collected by posting {@link RegisterDataMapTypesEvent}</li>
 *     <li>A server reload listener reads the raw files of all types from all data packs</li>
 *     <li>When the tags are loaded (after all mod initializers ran and after the common setup, which registers the camo
 *     container factories) the entries are resolved on the server and {@link DataMapsUpdatedEvent} is fired for every
 *     registry which has data maps. This is repeated after every {@code /reload}</li>
 *     <li>Every remote player receives the resolved maps in a {@link DataMapSyncPayload} when joining and after every
 *     reload, the client then fires {@link DataMapsUpdatedEvent} itself. The host of an integrated server shares the
 *     resolved maps with the server in-JVM and does not receive the payload</li>
 * </ul>
 * <p>
 * Owner: N-C2
 */
public final class DataMapSetup
{
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation LOADER_ID = Utils.id("data_maps");
    private static final ResourceLocation RESOLVE_PHASE = Utils.id("resolve_data_maps");

    public static void init()
    {
        RegisterDataMapTypesEvent event = ModEvents.post(new RegisterDataMapTypesEvent());
        DataMapManager.registerTypes(event.getTypes());

        PayloadTypeRegistry.playS2C().register(DataMapSyncPayload.TYPE, DataMapSyncPayload.CODEC);
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener()
        {
            @Override
            public ResourceLocation getFabricId()
            {
                return LOADER_ID;
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager)
            {
                DataMapManager.load(manager);
            }
        });

        // Must run after the default phase which runs the common setup, the camo container factories have to be
        // registered before the listeners of DataMapsUpdatedEvent rebuild the camo rotators
        Event<CommonLifecycleEvents.TagsLoaded> tagsLoaded = CommonLifecycleEvents.TAGS_LOADED;
        tagsLoaded.addPhaseOrdering(Event.DEFAULT_PHASE, RESOLVE_PHASE);
        tagsLoaded.register(RESOLVE_PHASE, DataMapSetup::onTagsLoaded);

        // Fired for each player when joining and for every player after a data pack reload
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register(DataMapSetup::onSyncDataPackContents);

        if (Platform.isClient())
        {
            ClientHooks.init();
        }
    }

    private static void onTagsLoaded(HolderLookup.Provider registries, boolean client)
    {
        Set<ResourceKey<? extends Registry<?>>> registryKeys;
        if (client)
        {
            // A remote client gets the resolved maps from the server, the host of an integrated server shares the
            // maps resolved by the server. The tags have changed though, so listeners must be notified
            registryKeys = getRegistryKeys();
        }
        else
        {
            registryKeys = DataMapManager.resolveAll(registries);
            for (DataMapType<?, ?> type : DataMapManager.getTypes())
            {
                LOGGER.info("Loaded data map '{}' with {} entries", type.id(), DataMapManager.getValues(type).size());
            }
        }
        fireUpdated(registryKeys);
    }

    private static void onSyncDataPackContents(ServerPlayer player, boolean joined)
    {
        // The host of an integrated server shares the resolved maps with the server in-JVM
        if (player.level().getServer().isSingleplayerOwner(player.getGameProfile())) return;

        if (ServerPlayNetworking.canSend(player, DataMapSyncPayload.TYPE))
        {
            ServerPlayNetworking.send(player, DataMapManager.getSyncPayload());
        }
    }

    private static Set<ResourceKey<? extends Registry<?>>> getRegistryKeys()
    {
        Set<ResourceKey<? extends Registry<?>>> keys = new LinkedHashSet<>();
        for (DataMapType<?, ?> type : DataMapManager.getTypes())
        {
            keys.add(type.registryKey());
        }
        return keys;
    }

    private static void fireUpdated(Set<ResourceKey<? extends Registry<?>>> registryKeys)
    {
        for (ResourceKey<? extends Registry<?>> registryKey : registryKeys)
        {
            ModEvents.post(new DataMapsUpdatedEvent(registryKey));
        }
    }

    // Isolated in a nested class to keep the client-only networking class from being loaded on a dedicated server
    private static final class ClientHooks
    {
        private static void init()
        {
            ClientPlayNetworking.registerGlobalReceiver(DataMapSyncPayload.TYPE, (payload, ctx) ->
            {
                // Handlers are invoked on the client thread
                Set<ResourceKey<? extends Registry<?>>> registryKeys = DataMapManager.applySynced(payload);
                fireUpdated(registryKeys);
            });
        }
    }

    private DataMapSetup() { }
}
