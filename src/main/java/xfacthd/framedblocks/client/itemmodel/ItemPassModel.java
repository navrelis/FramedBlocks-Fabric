package xfacthd.framedblocks.client.itemmodel;

import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import xfacthd.framedblocks.platform.model.BakedModelWrapper;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;

/**
 * Applies the camo tint and the additional item transform to the quads of a model while they are emitted for an item
 */
final class ItemPassModel extends BakedModelWrapper<BakedModel>
{
    private final IntUnaryOperator tint;
    @Nullable
    private final Matrix4f transform;

    ItemPassModel(BakedModel model, IntUnaryOperator tint, @Nullable Matrix4f transform)
    {
        super(model);
        this.tint = tint;
        this.transform = transform;
    }

    @Override
    public boolean isVanillaAdapter()
    {
        return false;
    }

    @Override
    public void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> randSupplier)
    {
        emitter.pushTransform(quad ->
        {
            if (quad.tintIndex() != -1)
            {
                int color = tint.applyAsInt(quad.tintIndex());
                for (int i = 0; i < 4; i++)
                {
                    quad.color(i, ARGB.multiply(quad.color(i), color));
                }
                quad.tintIndex(-1);
            }
            if (transform != null)
            {
                Vector3f pos = new Vector3f();
                for (int i = 0; i < 4; i++)
                {
                    transform.transformPosition(quad.copyPos(i, pos));
                    quad.pos(i, pos);
                }
            }
            return true;
        });
        originalModel.emitItemQuads(emitter, randSupplier);
        emitter.popTransform();
    }
}
