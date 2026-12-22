package io.github.xfacthd.framedblocks.client.render.block.state;

import io.github.xfacthd.framedblocks.api.util.SingleBlockFakeLevel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.jspecify.annotations.Nullable;

public class FramedBannerRenderState extends BlockEntityRenderState
{
    public @Nullable SingleBlockFakeLevel level;
    public float phase;
}
