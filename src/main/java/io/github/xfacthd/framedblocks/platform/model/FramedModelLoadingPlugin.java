package io.github.xfacthd.framedblocks.platform.model;

import com.mojang.logging.LogUtils;
import io.github.xfacthd.framedblocks.client.model.wrapping.ModelWrappingManager;
import io.github.xfacthd.framedblocks.common.data.StateCacheBuilder;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Drives the parts of NeoForge's model loading which FramedBlocks relies on:
 * <ul>
 *     <li>Model wrapper registration ({@link ModelWrappingManager#fireRegistration()}) and the state caches are
 *     guaranteed to be initialized before any blockstate definition is instantiated (also done by
 *     {@code FramedBlockModelDefinition#instantiate}, the blockstate loading runs in parallel to the plugin
 *     initialization)</li>
 *     <li>{@link ModelEvent.RegisterStandalone} is posted on every reload, the registered models become FRAPI extra
 *     models ({@link StandaloneModelKey#fabricKey()}), lookup through {@link ModelHelper#getStandaloneModel}</li>
 *     <li>{@link ModelEvent.BakingCompleted}: the baked block models are collected from the after-bake hook (all
 *     worker threads) and the event is posted on the client thread when the model manager applies the new models
 *     ({@code mixin.client.render.MixinModelManager}), i.e. before any section is rebuilt with them</li>
 * </ul>
 * Blockstate wrapping itself goes through the custom definition type {@code framedblocks_fabric:wrapper}, see
 * {@link CustomBlockModelDefinitions}.
 * <p>
 * Owner: N-B1
 */
public final class FramedModelLoadingPlugin implements ModelLoadingPlugin
{
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final FramedModelLoadingPlugin INSTANCE = new FramedModelLoadingPlugin();

    private static volatile Map<BlockState, BlockStateModel> bakedModels = new ConcurrentHashMap<>();

    private FramedModelLoadingPlugin() { }

    @Override
    public void initialize(Context ctx)
    {
        ensureWrappersRegistered();

        Map<BlockState, BlockStateModel> models = new ConcurrentHashMap<>();
        bakedModels = models;

        ModEvents.post(new ModelEvent.RegisterStandalone((key, model) -> addExtraModel(ctx, key, model)));

        // Runs last so that the collected models are the ones which end up in the model manager
        ctx.modifyBlockModelAfterBake().register(ModelModifier.WRAP_LAST_PHASE, (model, context) ->
        {
            models.put(context.state(), model);
            return model;
        });
    }

    /**
     * Initializes the state caches and fires the model wrapper registration if that didn't happen yet. Thread-safe
     */
    public static void ensureWrappersRegistered()
    {
        StateCacheBuilder.ensureStateCachesInitialized();
        ModelWrappingManager.fireRegistration();
    }

    /**
     * Called on the client thread at the end of {@code ModelManager#apply()}
     */
    public static void onModelsApplied()
    {
        Map<BlockState, BlockStateModel> models = bakedModels;
        bakedModels = new ConcurrentHashMap<>();
        if (models.isEmpty())
        {
            LOGGER.warn("No baked block models were collected during the model reload, skipping BakingCompleted");
            return;
        }
        ModEvents.post(new ModelEvent.BakingCompleted(new ModelEvent.BakingResult(models)));
    }

    @SuppressWarnings("unchecked")
    private static <T> void addExtraModel(Context ctx, StandaloneModelKey<?> key, UnbakedStandaloneModel<?> model)
    {
        ctx.addModel(((StandaloneModelKey<T>) key).fabricKey(), (UnbakedStandaloneModel<T>) model);
    }
}
