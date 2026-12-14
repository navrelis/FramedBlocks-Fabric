package xfacthd.framedblocks.client.loader.overlay;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.resources.model.*;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;
import xfacthd.framedblocks.client.util.SimpleModelState;

record OverlayGeometry(BlockModel wrapped, Vector3f offset, Vector3f scale) implements UnbakedModel
{
    public static final Vector3f VEC_ZERO = new Vector3f();

    @Override
    public void resolveDependencies(Resolver resolver)
    {
        wrapped.resolveDependencies(resolver);
    }

    @Override
    public BakedModel bake(
            TextureSlots textureSlots, ModelBaker baker, ModelState state, boolean ambientOcclusion, boolean blockLight, ItemTransforms transforms
    )
    {
        Transformation transformation = state.getRotation().compose(new Transformation(offset, null, scale, null));
        state = new SimpleModelState(transformation, state.isUvLocked());

        BakedModel model = UnbakedModel.bakeWithTopModelValues(wrapped, baker, state);
        return offset.equals(VEC_ZERO) ? model : new OverlayModel(model, offset, scale);
    }
}
