package xfacthd.framedblocks.client.loader.overlay;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import org.joml.Vector3f;
import net.fabricmc.fabric.api.client.model.ModelResourceProvider;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import org.slf4j.Logger;
import xfacthd.framedblocks.api.util.FramedConstants;
import xfacthd.framedblocks.api.util.Utils;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

/**
 * Replacement for the Forge geometry loader {@code framedblocks:overlay}.
 * <p>
 * Fabric has no custom JSON model loaders. Instead, {@link #createProvider(ResourceManager)} is registered as a
 * {@link ModelResourceProvider} supplier ({@code fabric-models-v0}): at the start of every model reload it finds all
 * block model JSONs in the mod's namespace which declare {@code "loader": "framedblocks_fabric:overlay"} and parses
 * them exactly like the Forge loader did. The returned provider serves the parsed models to the model loader in place
 * of the JSON files (see {@link xfacthd.framedblocks.client.model.ModelEventsBridge#init()}). The overlay models are
 * the 15 {@code *_frame} / {@code target_overlay} JSONs, which are registered as additional models by the leaf models
 * <p>
 * JSON format: {@code "model"} (required, a regular block model object, may use {@code "parent"}),
 * {@code "center"} (optional, array of three floats in pixels; the model is moved so that this point ends up at the
 * block center and scaled up very slightly)
 */
public final class OverlayLoader
{
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ResourceLocation ID = Utils.rl("overlay");
    private static final String LOADER_ID = ID.toString();
    private static final String MODEL_DIR = "models";
    private static final String JSON_SUFFIX = ".json";
    private static final Vector3f CENTER = new Vector3f(.5F, .5F, .5F);
    private static final Vector3f DEFAULT_SCALE = new Vector3f(1.001F, 1.001F, 1.001F);

    /**
     * Supplier of the model resource provider, called by the model loader at the start of every model reload on the
     * model loading worker thread
     */
    public static ModelResourceProvider createProvider(ResourceManager resourceManager)
    {
        Map<ResourceLocation, OverlayGeometry> models = loadOverlayModels(resourceManager);
        return (resourceId, context) -> models.get(resourceId);
    }

    /**
     * {@return the overlay models by model location (i.e. {@code framedblocks_fabric:block/redstone_frame})}
     */
    private static Map<ResourceLocation, OverlayGeometry> loadOverlayModels(ResourceManager resourceManager)
    {
        Map<ResourceLocation, OverlayGeometry> models = new HashMap<>();
        Map<ResourceLocation, Resource> resources = resourceManager.listResources(
                MODEL_DIR,
                file -> file.getNamespace().equals(FramedConstants.MOD_ID) && file.getPath().endsWith(JSON_SUFFIX)
        );
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet())
        {
            ResourceLocation file = entry.getKey();
            try (Reader reader = entry.getValue().openAsReader())
            {
                JsonObject obj = GsonHelper.parse(reader);
                if (!obj.has("loader") || !LOADER_ID.equals(GsonHelper.getAsString(obj, "loader")))
                {
                    continue;
                }

                String path = file.getPath();
                ResourceLocation modelId = new ResourceLocation(
                        file.getNamespace(),
                        path.substring(MODEL_DIR.length() + 1, path.length() - JSON_SUFFIX.length())
                );
                OverlayGeometry geometry = read(obj);
                geometry.wrapped().name = modelId.toString();
                models.put(modelId, geometry);
            }
            catch (IOException | JsonParseException | IllegalArgumentException e)
            {
                LOGGER.error("Failed to load model file {}", file, e);
            }
        }
        return models;
    }

    static OverlayGeometry read(JsonObject obj) throws JsonParseException
    {
        BlockModel model = BlockModel.fromString(GsonHelper.getAsJsonObject(obj, "model").toString());

        Vector3f offset = OverlayGeometry.VEC_ZERO;
        Vector3f scale = new Vector3f(DEFAULT_SCALE);

        if (obj.has("center"))
        {
            JsonArray arr = GsonHelper.getAsJsonArray(obj, "center");
            if (arr.size() != 3)
            {
                throw new JsonSyntaxException("Invalid center array, expected exactly three elements");
            }

            Vector3f center = new Vector3f(
                    GsonHelper.convertToFloat(arr.get(0), "center[0]") / 16F,
                    GsonHelper.convertToFloat(arr.get(1), "center[1]") / 16F,
                    GsonHelper.convertToFloat(arr.get(2), "center[2]") / 16F
            );

            offset = new Vector3f(CENTER);
            offset.sub(center);

            // Slightly skew the scale to avoid z-fighting on off-center models
            Vector3f scaleAdd = new Vector3f(.01F, .01F, .01F);
            scaleAdd.mul(Mth.abs(offset.x()), Mth.abs(offset.y()), Mth.abs(offset.z()));
            scale.add(scaleAdd);
        }

        return new OverlayGeometry(model, offset, scale);
    }



    private OverlayLoader() { }
}
