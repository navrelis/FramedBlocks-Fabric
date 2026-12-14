package io.github.xfacthd.framedblocks;

import com.google.common.collect.ImmutableSet;
import com.mojang.logging.LogUtils;
import io.github.xfacthd.framedblocks.api.blueprint.RegisterBlueprintCopyBehavioursEvent;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.capability.CapabilitySetup;
import io.github.xfacthd.framedblocks.common.compat.CompatHandler;
import io.github.xfacthd.framedblocks.common.config.ClientConfig;
import io.github.xfacthd.framedblocks.common.config.DevToolsConfig;
import io.github.xfacthd.framedblocks.common.config.ServerConfig;
import io.github.xfacthd.framedblocks.common.crafting.saw.FramingSawRecipeCache;
import io.github.xfacthd.framedblocks.common.data.BlueprintBehaviours;
import io.github.xfacthd.framedblocks.common.data.DataMapsSetup;
import io.github.xfacthd.framedblocks.common.data.FramedRegistries;
import io.github.xfacthd.framedblocks.common.data.NullCullPredicates;
import io.github.xfacthd.framedblocks.common.data.StateCacheBuilder;
import io.github.xfacthd.framedblocks.common.data.camo.CamoContainerFactories;
import io.github.xfacthd.framedblocks.common.data.camo.block.rotator.BlockCamoRotators;
import io.github.xfacthd.framedblocks.common.data.conpreds.ConnectionPredicates;
import io.github.xfacthd.framedblocks.common.data.cullupdate.CullingUpdateTracker;
import io.github.xfacthd.framedblocks.common.data.dynreg.DynamicRegistrySetup;
import io.github.xfacthd.framedblocks.common.data.facepreds.FullFacePredicates;
import io.github.xfacthd.framedblocks.common.data.overlaypreds.BlockOverlayPredicates;
import io.github.xfacthd.framedblocks.common.data.shapes.ShapeReloader;
import io.github.xfacthd.framedblocks.common.data.skippreds.SideSkipPredicates;
import io.github.xfacthd.framedblocks.common.item.FramedBlueprintItem;
import io.github.xfacthd.framedblocks.common.net.NetworkHandler;
import io.github.xfacthd.framedblocks.common.util.EventHandler;
import io.github.xfacthd.framedblocks.platform.Platform;
import io.github.xfacthd.framedblocks.platform.datamap.DataMapSetup;
import io.github.xfacthd.framedblocks.platform.datamap.DataMapsUpdatedEvent;
import io.github.xfacthd.framedblocks.platform.datamap.RegisterDataMapTypesEvent;
import io.github.xfacthd.framedblocks.platform.event.FreshBlockEntityQueue;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import io.github.xfacthd.framedblocks.platform.light.LightSetup;
import io.github.xfacthd.framedblocks.platform.net.NetworkSetup;
import io.github.xfacthd.framedblocks.platform.net.RegisterPayloadHandlersEvent;
import io.github.xfacthd.framedblocks.platform.transfer.RegisterCapabilitiesEvent;
import io.github.xfacthd.framedblocks.platform.transfer.TransferSetup;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

import java.util.Set;

public final class FramedBlocks implements ModInitializer
{
    public static final Logger LOGGER = LogUtils.getLogger();
    private static boolean commonSetupDone = false;
    private static volatile boolean initialized = false;

    @Override
    public void onInitialize()
    {
        // Configs are loaded when they are registered, NeoForge loads them before the registry events fire.
        // The registration of the content reads them, so they have to come first
        ClientConfig.init();
        ServerConfig.init();
        DevToolsConfig.init();

        // Diagonal Blocks decides per block at registration time whether to create a diagonal variant, so its block
        // factory overrides must be in place before the first framed block is registered
        CompatHandler.initEarly();

        // Registries which are populated by FBContent have to exist before the content is registered
        FramedRegistries.init();
        DynamicRegistrySetup.init();
        FBContent.init();

        ModEvents.addListener(RegisterCapabilitiesEvent.class, CapabilitySetup::onRegisterCapabilities);
        ModEvents.addListener(RegisterPayloadHandlersEvent.class, NetworkHandler::onRegisterPayloads);
        ModEvents.addListener(RegisterBlueprintCopyBehavioursEvent.class, BlueprintBehaviours::onRegisterBlueprintCopyBehaviours);
        ModEvents.addListener(RegisterDataMapTypesEvent.class, DataMapsSetup::onRegisterDataMapTypes);
        ModEvents.addListener(DataMapsUpdatedEvent.class, DataMapsSetup::onDataMapsUpdated);

        TransferSetup.init();
        NetworkSetup.init();
        DataMapSetup.init();
        LightSetup.init();
        extendPoiTypes();

        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register(FramedBlocks::onBlockEntityLoad);
        ServerTickEvents.START_LEVEL_TICK.register(FreshBlockEntityQueue::drain);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> FreshBlockEntityQueue.clear(false));
        if (Platform.isClient())
        {
            ClientHooks.init();
        }

        AttackBlockCallback.EVENT.register(EventHandler::onBlockLeftClick);
        ServerLifecycleEvents.SERVER_STOPPED.register(EventHandler::onServerShutdown);
        ServerLifecycleEvents.SERVER_STOPPED.register(CullingUpdateTracker::onServerShutdown);
        ServerTickEvents.START_LEVEL_TICK.register(CullingUpdateTracker::onServerLevelTick);
        FramingSawRecipeCache.init();

        if (!Utils.PRODUCTION)
        {
            ResourceLoader loader = ResourceLoader.get(PackType.SERVER_DATA);
            loader.registerReloadListener(ShapeReloader.LISTENER_ID, ShapeReloader.INSTANCE);
            loader.registerReloadListener(StateCacheBuilder.CacheReloader.LISTENER_ID, StateCacheBuilder.CacheReloader.INSTANCE);
            // The state caches are derived from the shapes, keep the order of the NeoForge listener registration
            loader.addListenerOrdering(ShapeReloader.LISTENER_ID, StateCacheBuilder.CacheReloader.LISTENER_ID);
        }

        FullFacePredicates.PREDICATES.initialize();
        SideSkipPredicates.PREDICATES.initialize();
        ConnectionPredicates.PREDICATES.initialize();
        BlockOverlayPredicates.PREDICATES.initialize();
        NullCullPredicates.PREDICATES.initialize();

        CompatHandler.init();

        // Tags are loaded on both sides after all mods were initialized and all registries are complete, which makes
        // this the closest equivalent to NeoForge's common setup
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> onCommonSetup());

        initialized = true;
    }

    // Plain flag so that early users (SystemReport is created before Minecraft's bootstrap) can check it without loading any config or registry classes
    public static boolean isInitialized()
    {
        return initialized;
    }

    // Synchronized so that concurrent callers (integrated server and client thread) only return once the setup is complete
    private static synchronized void onCommonSetup()
    {
        if (!commonSetupDone)
        {
            StateCacheBuilder.ensureStateCachesInitialized();
            FramedBlueprintItem.init();
            CompatHandler.commonSetup();
            CamoContainerFactories.registerCamoFactories();
            commonSetupDone = true;
        }
    }

    // NeoForge calls BlockEntity#onLoad() at the start of the next block entity tick. The Fabric load events fire from
    // inside LevelChunk#setBlockEntity(), potentially while the chunk is still being loaded and before the BE data was
    // loaded, so the call is deferred to the start of the next level tick
    private static void onBlockEntityLoad(BlockEntity be, Level level)
    {
        FreshBlockEntityQueue.enqueue(be, level);
    }

    private static void extendPoiTypes()
    {
        Holder<PoiType> holder = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getOrThrow(PoiTypes.LIGHTNING_ROD);
        Set<BlockState> addedStates = ImmutableSet.copyOf(
                FBContent.BLOCK_FRAMED_LIGHTNING_ROD.value().getStateDefinition().getPossibleStates()
        );

        PoiType type = holder.value();
        type.matchingStates = ImmutableSet.<BlockState>builder().addAll(type.matchingStates).addAll(addedStates).build();
        PoiTypes.registerBlockStates(holder, addedStates);
    }

    public static String getBlockEntityWarning()
    {
        return """

               \t\tThe 'allowBlockEntities' setting in the framedblocks_fabric-server.toml config file is enabled.
               \t\tIf this crash happened in FramedBlocks code, please try the following solutions before reporting:
               \t\t- If you can identify the block that was used as a camo and resulted in the crash, add the block to the blacklist tag
               \t\t- If you can't identify the block or the crash wasn't fixed, make a backup of the world and disable the mentioned config setting
               \t\tIf the crash still happens, please report it on the FramedBlocks GitHub repository
               """;
    }

    // Isolated in a nested class to keep the client-only event classes from being loaded on a dedicated server
    private static final class ClientHooks
    {
        private static void init()
        {
            ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register(FramedBlocks::onBlockEntityLoad);
            ClientTickEvents.START_LEVEL_TICK.register(FreshBlockEntityQueue::drain);
            ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FreshBlockEntityQueue.clear(true));
        }
    }
}
