package xfacthd.framedblocks.client.model;

import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
import net.minecraft.client.resources.model.*;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import xfacthd.framedblocks.client.loader.overlay.OverlayLoader;
import xfacthd.framedblocks.platform.model.ModelBridge;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Bridges the Forge 43 model events the mod relies on onto Fabric API 0.77 ({@code fabric-models-v0}):
 * <ul>
 *     <li>{@link ModelEvent.RegisterAdditional}: fired from an {@code ExtraModelProvider} at the start of every
 *     model reload (model loading worker thread, inside the {@code ModelBakery} constructor), the registered models
 *     are added as top-level models. A {@code ModelResourceProvider} serves the {@code framedblocks_fabric:overlay}
 *     models (see {@link OverlayLoader})</li>
 *     <li>{@link ModelEvent.ModifyBakingResult} and {@link ModelEvent.BakingCompleted}: fired by
 *     {@code MixinModelManager} on the render thread in {@code ModelManager#apply()}, after the models were baked
 *     and stored as the model registry and before {@code BlockModelShaper#rebuildCache()} (the position of Forge's
 *     {@code ForgeHooksClient.onModelBake()}), with the mutable model registry</li>
 * </ul>
 * {@link #init()} must be called once from the client initializer, listeners must be registered before the first
 * resource reload (i.e. in the client initializer as well)
 */
public final class ModelEventsBridge
{
    private static final List<Consumer<ModelEvent.RegisterAdditional>> REGISTER_ADDITIONAL_LISTENERS = new CopyOnWriteArrayList<>();
    private static final List<Consumer<ModelEvent.ModifyBakingResult>> MODIFY_BAKING_RESULT_LISTENERS = new CopyOnWriteArrayList<>();
    private static final List<Consumer<ModelEvent.BakingCompleted>> BAKING_COMPLETED_LISTENERS = new CopyOnWriteArrayList<>();
    private static boolean initialized = false;
    @Nullable
    private static volatile ModelBakery modelBakery = null;
    private static volatile Map<ResourceLocation, BakedModel> bakedModels = Map.of();

    /**
     * Register the extra model provider and the overlay model resource provider, to be called once from the client
     * initializer
     */
    public static synchronized void init()
    {
        if (initialized)
        {
            return;
        }
        initialized = true;
        ModelLoadingRegistry.INSTANCE.registerModelProvider((resourceManager, out) -> fireRegisterAdditional(out));
        ModelLoadingRegistry.INSTANCE.registerResourceProvider(OverlayLoader::createProvider);
    }

    public static void addRegisterAdditionalListener(Consumer<ModelEvent.RegisterAdditional> listener)
    {
        REGISTER_ADDITIONAL_LISTENERS.add(Objects.requireNonNull(listener));
    }

    public static void addModifyBakingResultListener(Consumer<ModelEvent.ModifyBakingResult> listener)
    {
        MODIFY_BAKING_RESULT_LISTENERS.add(Objects.requireNonNull(listener));
    }

    public static void addBakingCompletedListener(Consumer<ModelEvent.BakingCompleted> listener)
    {
        BAKING_COMPLETED_LISTENERS.add(Objects.requireNonNull(listener));
    }

    /**
     * {@return the {@link ModelBakery} of the last completed model reload or {@code null} before the first one}
     * Replacement for Forge's {@code ModelManager#getModelBakery()}
     */
    @Nullable
    public static ModelBakery getModelBakery()
    {
        return modelBakery;
    }

    /**
     * {@return an unmodifiable view of the baked top-level models of the last completed model reload}
     * Replacement for {@code ModelManager#getModelBakery().getBakedTopLevelModels()}
     */
    public static Map<ResourceLocation, BakedModel> getBakedModels()
    {
        return bakedModels;
    }



    private static void fireRegisterAdditional(Consumer<ResourceLocation> out)
    {
        Set<ResourceLocation> additionalModels = new LinkedHashSet<>();
        ModelEvent.RegisterAdditional event = new ModelEvent.RegisterAdditional(additionalModels::add);
        for (Consumer<ModelEvent.RegisterAdditional> listener : REGISTER_ADDITIONAL_LISTENERS)
        {
            listener.accept(event);
        }
        additionalModels.forEach(out);
    }

    /**
     * Called by {@code MixinModelManager} on the render thread in {@code ModelManager#apply()} directly before the
     * block state to model cache is rebuilt from the given mutable model registry
     */
    @ApiStatus.Internal
    public static void onModifyBakingResult(Map<ResourceLocation, BakedModel> models, ModelBakery bakery)
    {
        // Quads captured from models implementing the Fabric Rendering API refer to the models being replaced
        ModelBridge.clearCaches();

        modelBakery = bakery;
        bakedModels = Collections.unmodifiableMap(models);

        ModelEvent.ModifyBakingResult modifyEvent = new ModelEvent.ModifyBakingResult(models, bakery);
        for (Consumer<ModelEvent.ModifyBakingResult> listener : MODIFY_BAKING_RESULT_LISTENERS)
        {
            listener.accept(modifyEvent);
        }
    }

    @ApiStatus.Internal
    public static void onBakingCompleted(ModelManager modelManager, Map<ResourceLocation, BakedModel> models)
    {
        ModelBakery bakery = Objects.requireNonNull(modelBakery);
        ModelEvent.BakingCompleted completedEvent = new ModelEvent.BakingCompleted(modelManager, models, bakery);
        for (Consumer<ModelEvent.BakingCompleted> listener : BAKING_COMPLETED_LISTENERS)
        {
            listener.accept(completedEvent);
        }
    }



    private ModelEventsBridge() { }
}
