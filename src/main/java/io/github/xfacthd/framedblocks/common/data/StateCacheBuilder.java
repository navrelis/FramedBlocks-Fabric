package io.github.xfacthd.framedblocks.common.data;

import com.google.common.base.Stopwatch;
import io.github.xfacthd.framedblocks.FramedBlocks;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.block.cache.StateCache;
import io.github.xfacthd.framedblocks.api.util.Utils;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import java.util.Collection;
import java.util.List;
import io.github.xfacthd.framedblocks.common.data.shapes.ShapeReloader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.Map;

public final class StateCacheBuilder
{
    private static volatile boolean cachesBuilt = false;

    public static void ensureStateCachesInitialized()
    {
        if (!cachesBuilt)
        {
            synchronized (StateCacheBuilder.class)
            {
                if (!cachesBuilt)
                {
                    initializeStateCaches();
                    cachesBuilt = true;
                }
            }
        }
    }

    private static void initializeStateCaches()
    {
        FramedBlocks.LOGGER.debug("Initializing custom state metadata caches");
        Stopwatch watch = Stopwatch.createStarted();
        long[] stateCount = new long[] { 0 };
        ObjectOpenHashSet<StateCache> cacheDedup = new ObjectOpenHashSet<>();
        cacheDedup.add(StateCache.EMPTY);
        BuiltInRegistries.BLOCK.entrySet()
                .stream()
                .map(Map.Entry::getValue)
                .filter(block -> block instanceof IFramedBlock)
                .map(Block::getStateDefinition)
                .map(StateDefinition::getPossibleStates)
                .forEach(states ->
                {
                    for (BlockState state : states)
                    {
                        StateCache cache = ((IFramedBlock) state.getBlock()).initCache(state);
                        cache = cacheDedup.addOrGet(cache);
                        state.framedblocks$initCache(cache);
                    }
                    stateCount[0] += states.size();
                });
        watch.stop();
        FramedBlocks.LOGGER.debug("Initialized {} unique caches for {} states in {}", cacheDedup.size(), stateCount[0], watch);
    }

    public static final class CacheReloader implements ResourceManagerReloadListener, IdentifiableResourceReloadListener
    {
        public static final CacheReloader INSTANCE = new CacheReloader();
        public static final ResourceLocation LISTENER_ID = Utils.id("state_caches");

        private CacheReloader() { }

        @Override
        public ResourceLocation getFabricId()
        {
            return LISTENER_ID;
        }

        @Override
        public Collection<ResourceLocation> getFabricDependencies()
        {
            return List.of(ShapeReloader.LISTENER_ID);
        }

        @Override
        public void onResourceManagerReload(ResourceManager mgr)
        {
            initializeStateCaches();
        }
    }

    private StateCacheBuilder() { }
}
