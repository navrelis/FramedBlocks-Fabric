package xfacthd.framedblocks.api.model.wrapping.itemmodel;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import xfacthd.framedblocks.api.util.Utils;

import java.util.function.Predicate;

public final class TranslatedItemModelInfo implements ItemModelInfo
{
    public static final TranslatedItemModelInfo HAND_Y_HALF_UP = TranslatedItemModelInfo.hand(0F, .5F, 0F);

    private final Predicate<ItemTransforms.TransformType> ctxSelector;
    private final float tx;
    private final float ty;
    private final float tz;

    public TranslatedItemModelInfo(Predicate<ItemTransforms.TransformType> ctxSelector, float tx, float ty, float tz)
    {
        this.ctxSelector = ctxSelector;
        this.tx = tx;
        this.ty = ty;
        this.tz = tz;
    }

    @Override
    public void applyItemTransform(PoseStack poseStack, ItemTransforms.TransformType ctx, boolean leftHand)
    {
        if (ctxSelector.test(ctx))
        {
            poseStack.translate(tx, ty, tz);
        }
    }



    public static TranslatedItemModelInfo hand(float tx, float ty, float tz)
    {
        return new TranslatedItemModelInfo(Utils::isHandContext, tx, ty, tz);
    }

    public static TranslatedItemModelInfo handOrGui(float tx, float ty, float tz)
    {
        return new TranslatedItemModelInfo(ctx -> Utils.isHandContext(ctx) || ctx == ItemTransforms.TransformType.GUI, tx, ty, tz);
    }

    public static TranslatedItemModelInfo handGuiOrFixed(float tx, float ty, float tz)
    {
        return new TranslatedItemModelInfo(
                ctx -> Utils.isHandContext(ctx) || ctx == ItemTransforms.TransformType.GUI || ctx == ItemTransforms.TransformType.FIXED,
                tx, ty, tz
        );
    }
}
