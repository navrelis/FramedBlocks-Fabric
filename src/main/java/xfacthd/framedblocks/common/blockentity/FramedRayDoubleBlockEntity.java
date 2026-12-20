package xfacthd.framedblocks.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import xfacthd.framedblocks.common.FBContent;

/**
 * Double block whose hit test casts a ray. 1.20.1 has no player at hit time, the ray runs along the normal of the hit face
 */
public class FramedRayDoubleBlockEntity extends FramedDoubleBlockEntity
{
    public FramedRayDoubleBlockEntity(BlockPos pos, BlockState state)
    {
        super(FBContent.BE_TYPE_FRAMED_DOUBLE_BLOCK.get(), pos, state);
    }

    protected FramedRayDoubleBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }

    @Override
    protected final boolean hitSecondary(BlockHitResult hit)
    {
        Vec3 normal = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
        return hitSecondary(hit, normal.reverse(), hit.getLocation().add(normal));
    }

    protected boolean hitSecondary(BlockHitResult hit, Vec3 lookVec, Vec3 eyePos)
    {
        lookVec = lookVec.normalize().multiply(1D/16D, 1D/16D, 1D/16D);
        Vec3 vecStart = hit.getLocation().subtract(lookVec);
        Vec3 vecEnd = hit.getLocation().add(lookVec);

        VoxelShape shapeSec = getBlockPair().getB().getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        BlockHitResult clipSec = shapeSec.clip(vecStart, vecEnd, worldPosition);
        if (clipSec == null)
        {
            return false;
        }

        VoxelShape shapePri = getBlockPair().getA().getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        BlockHitResult clipPri = shapePri.clip(vecStart, vecEnd, worldPosition);
        if (clipPri == null)
        {
            return true;
        }

        return eyePos.distanceToSqr(clipSec.getLocation()) < eyePos.distanceToSqr(clipPri.getLocation());
    }
}
