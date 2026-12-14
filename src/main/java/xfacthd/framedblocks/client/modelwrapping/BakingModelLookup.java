package xfacthd.framedblocks.client.modelwrapping;

import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.renderer.block.model.UnbakedBlockStateModel;
import xfacthd.framedblocks.mixin.client.render.AccessorModelBakerImpl;
import net.minecraft.client.resources.model.*;
import xfacthd.framedblocks.api.model.wrapping.ModelLookup;
import xfacthd.framedblocks.mixin.client.render.AccessorModelBakery;
import xfacthd.framedblocks.platform.model.ModelBridge;

/**
 * {@link ModelLookup} usable while models are being baked, at which point the looked up model may not be baked yet.
 * <p>
 * Standalone models are baked through the active baker and are therefore shared with the model registry. Models
 * of block states and items which were not baked yet are baked separately without any modifications applied to
 * them, the registry will later hold another instance of such a model
 */
final class BakingModelLookup implements ModelLookup
{
    private final ModelBaker baker;

    BakingModelLookup(ModelBaker baker)
    {
        this.baker = baker;
    }

    @Override
    public BakedModel get(ModelResourceLocation id)
    {
        if (ModelBridge.isStandalone(id))
        {
            return baker.bake(id.id(), BlockModelRotation.X0_Y0);
        }

        ModelBakery bakery = ((AccessorModelBakerImpl) baker).framedblocks$getBakery();
        UnbakedBlockStateModel unbakedModel = ((AccessorModelBakery) bakery).framedblocks$getBlockStateModels().get(id);
        return unbakedModel == null ? null : unbakedModel.bake(baker);
    }
}
