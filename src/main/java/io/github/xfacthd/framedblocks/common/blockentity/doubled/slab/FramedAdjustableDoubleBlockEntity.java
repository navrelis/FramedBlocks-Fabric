package io.github.xfacthd.framedblocks.common.blockentity.doubled.slab;

import io.github.xfacthd.framedblocks.api.block.IFramedDoubleBlock;
import io.github.xfacthd.framedblocks.api.block.blockentity.FramedDoubleBlockEntity;
import io.github.xfacthd.framedblocks.api.block.blockentity.NetworkValueInput;
import io.github.xfacthd.framedblocks.api.block.doubleblock.DoubleBlockParts;
import io.github.xfacthd.framedblocks.api.blueprint.BlueprintData;
import io.github.xfacthd.framedblocks.api.util.MathUtils;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.block.slab.FramedAdjustableDoubleBlock;
import io.github.xfacthd.framedblocks.common.blockentity.PackedCollapsibleBlockOffsets;
import io.github.xfacthd.framedblocks.common.blockentity.special.ICollapsibleBlockEntity;
import io.github.xfacthd.framedblocks.common.blockentity.special.ICollapsibleCopycatBlockEntity;
import io.github.xfacthd.framedblocks.common.data.component.AdjustableDoubleBlockData;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FramedAdjustableDoubleBlockEntity extends FramedDoubleBlockEntity implements ICollapsibleBlockEntity, ICollapsibleCopycatBlockEntity
{
    private static final int MIN_PART_HEIGHT = 1;
    private static final int MAX_PART_HEIGHT = 15;
    public static final int CENTER_PART_HEIGHT = 8;

    private final OffsetPacker offsetPacker;
    private int firstHeight = CENTER_PART_HEIGHT;

    private FramedAdjustableDoubleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, OffsetPacker offsetPacker)
    {
        super(type, pos, state);
        this.offsetPacker = offsetPacker;
    }

    @Override
    protected boolean hitSecondary(BlockHitResult hit, Vec3 lookVec, Vec3 eyePos)
    {
        Direction facing = getFacing(getBlockState());
        Direction face = hit.getDirection();
        if (face == facing.getOpposite()) return false;
        if (face == facing) return true;

        int y = (int)(MathUtils.fractionInDir(hit.getLocation(), facing) * 16F);
        return y > firstHeight;
    }

    public boolean handleDeform(Player player)
    {
        HitResult hit = player.pick(10D, 1F, false);
        if (!(hit instanceof BlockHitResult blockHit))
        {
            return false;
        }

        Direction facing = getFacing(getBlockState());
        Direction faceHit = blockHit.getDirection();
        if (faceHit.getAxis() != facing.getAxis())
        {
            return false;
        }

        if (!level().isClientSide())
        {
            boolean upwards = faceHit == facing.getOpposite() ^ player.isShiftKeyDown();
            boolean changed = false;
            if (!upwards && firstHeight > MIN_PART_HEIGHT)
            {
                firstHeight--;
                changed = true;
            }
            else if (upwards && firstHeight < MAX_PART_HEIGHT)
            {
                firstHeight++;
                changed = true;
            }
            if (changed)
            {
                level().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
                setChangedWithoutSignalUpdate();
            }
        }
        return true;
    }

    @Override
    public int getVertexOffset(BlockState state, int vertex)
    {
        DoubleBlockParts parts = getParts();
        if (state == parts.stateOne())
        {
            return 16 - firstHeight;
        }
        if (state == parts.stateTwo())
        {
            return firstHeight;
        }
        return 0;
    }

    @Override
    public int getFaceOffset(BlockState state, Direction side)
    {
        Direction facing = getFacing(getBlockState());
        DoubleBlockParts parts = getParts();
        if (state == parts.stateOne() && side == facing)
        {
            return 16 - firstHeight;
        }
        if (state == parts.stateTwo() && side == facing.getOpposite())
        {
            return firstHeight;
        }
        return 0;
    }

    @Override
    public int getPackedOffsets(BlockState state)
    {
        DoubleBlockParts parts = getParts();
        if (state == parts.stateOne())
        {
            return offsetPacker.pack(getBlockState(), firstHeight, false);
        }
        if (state == parts.stateTwo())
        {
            return offsetPacker.pack(getBlockState(), firstHeight, true);
        }
        return 0;
    }

    @Override
    protected void attachAdditionalModelData(ModelData.Builder builder)
    {
        builder.with(PackedCollapsibleBlockOffsets.PROPERTY, offsetPacker.packDouble(getBlockState(), firstHeight));
    }

    private static Direction getFacing(BlockState state)
    {
        return ((FramedAdjustableDoubleBlock) state.getBlock()).getFacing(state);
    }

    @Override
    protected void writeToDataPacket(CompoundTag nbt, HolderLookup.Provider lookupProvider)
    {
        super.writeToDataPacket(nbt, lookupProvider);
        nbt.putInt("first_height", firstHeight);
    }

    @Override
    protected boolean readFromDataPacket(CompoundTag nbt, HolderLookup.Provider lookupProvider)
    {
        boolean needUpdate = super.readFromDataPacket(nbt, lookupProvider);

        int height = nbt.getIntOr("first_height", CENTER_PART_HEIGHT);
        if (height != firstHeight)
        {
            firstHeight = height;

            input.requestRenderUpdate();
            input.requestCullingUpdate();
        }

        return needUpdate;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider)
    {
        CompoundTag nbt = super.getUpdateTag(provider);
        nbt.putInt("first_height", firstHeight);
        return nbt;
    }

    @Override
    public void handleUpdateTag(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.handleUpdateTag(nbt, provider);
        firstHeight = nbt.getIntOr("first_height", CENTER_PART_HEIGHT);
    }

    @Override
    protected BlueprintData appendCustomBlueprintData(BlueprintData blueprintData)
    {
        return blueprintData.withCustomData(FBContent.DC_TYPE_ADJ_DOUBLE_BLOCK_DATA, new AdjustableDoubleBlockData(firstHeight));
    }

    @Override
    protected void applyCustomDataFromBlueprint(TypedDataComponent<?> auxData)
    {
        if (auxData.value() instanceof AdjustableDoubleBlockData(int height))
        {
            firstHeight = height;
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag)
    {
        super.removeComponentsFromTag(tag);
        tag.remove("first_height");
    }

    @Override
    protected void collectMiscComponents(DataComponentMap.Builder builder)
    {
        builder.set(FBContent.DC_TYPE_ADJ_DOUBLE_BLOCK_DATA.value(), new AdjustableDoubleBlockData(firstHeight));
    }

    @Override
    protected void applyMiscComponents(DataComponentGetter input)
    {
        AdjustableDoubleBlockData blockData = input.get(FBContent.DC_TYPE_ADJ_DOUBLE_BLOCK_DATA.value());
        if (blockData != null)
        {
            firstHeight = blockData.firstHeight();
        }
    }

    @Override
    public void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.saveAdditional(nbt, provider);
        nbt.putInt("first_height", firstHeight);
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.loadAdditional(nbt, provider);
        firstHeight = nbt.getIntOr("first_height", CENTER_PART_HEIGHT);
    }



    public static FramedAdjustableDoubleBlockEntity standard(BlockPos pos, BlockState state)
    {
        return new FramedAdjustableDoubleBlockEntity(
                FBContent.BE_TYPE_FRAMED_ADJ_DOUBLE_BLOCK.value(),
                pos,
                state,
                FramedAdjustableDoubleBlockEntity::getPackedOffsetsStandard
        );
    }

    public static FramedAdjustableDoubleBlockEntity copycat(BlockPos pos, BlockState state)
    {
        return new FramedAdjustableDoubleBlockEntity(
                FBContent.BE_TYPE_FRAMED_ADJ_DOUBLE_COPYCAT_BLOCK.value(),
                pos,
                state,
                FramedAdjustableDoubleBlockEntity::getPackedOffsetsCopycat
        );
    }

    public static int getPackedOffsetsStandard(BlockState state, int firstHeight, boolean right)
    {
        if (!right)
        {
            firstHeight = 16 - firstHeight;
        }

        int result = 0;
        for (int i = 0; i < 4; i++)
        {
            result |= (firstHeight << (i * 5));
        }
        return result;
    }

    public static int getPackedOffsetsCopycat(BlockState state, int firstHeight, boolean right)
    {
        Direction facing = getFacing(state);
        if (right)
        {
            facing = facing.getOpposite();
        }
        else
        {
            firstHeight = 16 - firstHeight;
        }
        return firstHeight << (facing.ordinal() * 4);
    }

    public interface OffsetPacker
    {
        int pack(BlockState state, int firstHeight, boolean right);

        default PackedCollapsibleBlockOffsets packDouble(BlockState state, int firstHeight)
        {
            DoubleBlockParts parts = ((IFramedDoubleBlock) state.getBlock()).getCache(state).getParts();
            return new PackedCollapsibleBlockOffsets.Double(parts, pack(state, firstHeight, false), pack(state, firstHeight, true));
        }
    }
}
