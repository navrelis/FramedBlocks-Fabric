package xfacthd.framedblocks.api.model.wrapping.itemmodel;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.block.model.ItemTransforms;

public interface ItemModelInfo
{
    ItemModelInfo DEFAULT = new ItemModelInfo() {};

    /**
     * Apply additional transforms to the item when it's rendered in the given display context
     */
    default void applyItemTransform(PoseStack poseStack, ItemTransforms.TransformType ctx, boolean leftHand) { }
}
