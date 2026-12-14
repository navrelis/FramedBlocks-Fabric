package xfacthd.framedblocks.api.block.render;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import xfacthd.framedblocks.api.block.blockentity.IFramedDoubleBlockEntity;
import xfacthd.framedblocks.api.model.util.ModelUtils;
import xfacthd.framedblocks.api.util.*;

public class FramedBlockColor implements BlockColor
{
    public static final FramedBlockColor INSTANCE = new FramedBlockColor();

    @Override
    public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex)
    {
        if (level != null && pos != null)
        {
            BlockEntity be = level.getBlockEntity(pos);
            if (tintIndex < -1 && be instanceof IFramedDoubleBlockEntity dbe)
            {
                tintIndex = ModelUtils.decodeSecondaryTintIndex(tintIndex);
                return dbe.getCamoTwo().getTintColor(level, pos, tintIndex);
            }
            else if (tintIndex >= 0 && be instanceof FramedBlockEntity fbe)
            {
                return fbe.getCamo().getTintColor(level, pos, tintIndex);
            }
        }
        return -1;
    }
}
