package io.github.xfacthd.framedblocks.common.blockentity.special;

import io.github.xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import io.github.xfacthd.framedblocks.api.block.blockentity.NetworkValueInput;
import io.github.xfacthd.framedblocks.api.blueprint.BlueprintData;
import io.github.xfacthd.framedblocks.api.util.DirUtils;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.blockentity.PackedCollapsibleBlockOffsets;
import io.github.xfacthd.framedblocks.common.data.PropertyHolder;
import io.github.xfacthd.framedblocks.common.data.collapsible.HammerTarget;
import io.github.xfacthd.framedblocks.common.data.collapsible.NeighborVertex;
import io.github.xfacthd.framedblocks.common.data.collapsible.TargetCalculator;
import io.github.xfacthd.framedblocks.common.data.collapsible.VertexMappings;
import io.github.xfacthd.framedblocks.common.data.component.CollapsibleBlockData;
import io.github.xfacthd.framedblocks.common.data.property.NullableDirection;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class FramedCollapsibleBlockEntity extends FramedBlockEntity implements ICollapsibleBlockEntity
{
    public static final int DIRECTIONS = Direction.values().length;
    public static final int VERTEX_COUNT = 4;
    private static final int BIT_PER_VERTEX = 5;
    private static final int VERTEX_MASK = ~(-1 << BIT_PER_VERTEX);

    private int packedOffsets = 0;

    public FramedCollapsibleBlockEntity(BlockPos pos, BlockState state)
    {
        super(FBContent.BE_TYPE_FRAMED_COLLAPSIBLE_BLOCK.value(), pos, state);
    }

    public void handleDeform(Player player)
    {
        HitResult hit = player.pick(10D, 1F, false);
        if (!(hit instanceof BlockHitResult blockHit)) return;

        HammerTarget target = TargetCalculator.computeTarget(this, player, blockHit, true, 1F);
        if (target == null) return;

        int vert = vertexFromHit(target.face(), target.pos());
        if (vert == 4)
        {
            for (int i = 0; i < 4; i++)
            {
                handleDeformOfVertex(player, target, i);
            }
        }
        else
        {
            handleDeformOfVertex(player, target, vert);
        }
    }

    private void handleDeformOfVertex(Player player, HammerTarget target, int vert)
    {
        Direction oldFace = target.oldFace();
        Direction faceHit = target.face();
        int offset = getVertexOffset(vert);
        if (player.isShiftKeyDown() && oldFace != null && offset > 0)
        {
            int newOffset = offset - 1;

            applyDeformation(vert, newOffset, faceHit, oldFace);
            deformNeighbors(faceHit, vert, newOffset);
        }
        else if (!player.isShiftKeyDown() && offset < 16)
        {
            int newOffset = offset + 1;

            applyDeformation(vert, newOffset, faceHit, oldFace);
            deformNeighbors(faceHit, vert, newOffset);
        }
    }

    @SuppressWarnings("ConstantConditions")
    private void applyDeformation(int vertex, int offset, Direction faceHit, @Nullable Direction oldFace)
    {
        offset = Mth.clamp(offset, 0, 16);

        if (offset == getVertexOffset(vertex))
        {
            return;
        }

        setVertexOffset(vertex, offset);

        if (offset == 0)
        {
            boolean noOffsets = true;
            for (int i = 0; i < 4; i++)
            {
                if (getVertexOffset(i) > 0)
                {
                    noOffsets = false;
                    break;
                }
            }

            updateStateAndSync(oldFace, noOffsets ? null : oldFace);
        }
        else
        {
            updateStateAndSync(oldFace, faceHit);
        }

        setChangedWithoutSignalUpdate();
    }

    private void updateStateAndSync(@Nullable Direction oldFace, @Nullable Direction newFace)
    {
        if (oldFace != newFace)
        {
            NullableDirection face = NullableDirection.fromDirection(newFace);
            BlockState newState = getBlockState().setValue(PropertyHolder.NULLABLE_FACE, face);
            level().setBlock(worldPosition, newState, Block.UPDATE_ALL);
        }
        else
        {
            level().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    private void deformNeighbors(Direction faceHit, int srcVert, int offset)
    {
        NeighborVertex[] verts = VertexMappings.getNeighbors(faceHit, srcVert);
        for (int i = 0; i < 3; i++)
        {
            NeighborVertex vert = verts[i];
            BlockPos pos = worldPosition.offset(vert.offset());
            if (level().getBlockEntity(pos) instanceof FramedCollapsibleBlockEntity be)
            {
                Direction oldFace = be.getCollapsedFace();
                if (oldFace == null || oldFace == faceHit)
                {
                    be.applyDeformation(vert.targetVert(), offset, faceHit, oldFace);
                }
            }
        }
    }

    private void setVertexOffset(int vertex, int offset)
    {
        int idx = vertex * BIT_PER_VERTEX;
        int mask = VERTEX_MASK << idx;
        packedOffsets = (packedOffsets & ~mask) | (offset << idx);
    }

    public static int vertexFromHit(Direction faceHit, Vec3 loc)
    {
        if (DirUtils.isY(faceHit))
        {
            double ax = Math.abs((loc.x - .5) * 4D);
            double az = Math.abs((loc.z - .5) * 4D);
            if (ax >= 0D && ax <= 1D && az >= 0D && az <= 1D && az <= (1D - ax))
            {
                return 4;
            }

            if ((loc.z < .5F) == (faceHit == Direction.UP))
            {
                return loc.x < .5F ? 0 : 3;
            }
            else
            {
                return loc.x < .5F ? 1 : 2;
            }
        }
        else
        {
            double xz = DirUtils.isX(faceHit) ? loc.z : loc.x;
            double axz = Math.abs((xz - .5) * 4D);
            double ay = Math.abs((loc.y - .5D) * 4D);
            if (axz >= 0D && axz <= 1D && ay >= 0D && ay <= 1D && ay <= (1D - axz))
            {
                return 4;
            }

            boolean positive = faceHit == Direction.SOUTH || faceHit == Direction.WEST;
            if (loc.y < .5F)
            {
                return (xz < .5F) == positive ? 1 : 2;
            }
            else
            {
                return (xz < .5F) == positive ? 0 : 3;
            }
        }
    }

    @Nullable
    public Direction getCollapsedFace()
    {
        return getBlockState().getValue(PropertyHolder.NULLABLE_FACE).toNullableDirection();
    }

    public int getVertexOffset(int vertex)
    {
        return packedOffsets >> (vertex * 5) & 0x1F;
    }

    @Override
    public int getVertexOffset(BlockState state, int vertex)
    {
        return getVertexOffset(vertex);
    }

    @Override
    public int getPackedOffsets(BlockState state)
    {
        return packedOffsets;
    }

    @Override
    protected void attachAdditionalModelData(ModelData.Builder builder)
    {
        builder.with(PackedCollapsibleBlockOffsets.PROPERTY, new PackedCollapsibleBlockOffsets.Single(packedOffsets));
    }

    @Override
    protected void writeToDataPacket(CompoundTag nbt, HolderLookup.Provider lookupProvider)
    {
        super.writeToDataPacket(nbt, lookupProvider);
        nbt.putInt("offsets", packedOffsets);
        nbt.putByte("face", (byte) (collapsedFace == null ? -1 : collapsedFace.get3DDataValue()));
    }

    @Override
    protected boolean readFromDataPacket(CompoundTag nbt, HolderLookup.Provider lookupProvider)
    {
        boolean needUpdate = super.readFromDataPacket(nbt, lookupProvider);

        int packed = nbt.getIntOr("offsets", 0);
        if (packed != packedOffsets)
        {
            packedOffsets = packed;

            input.requestRenderUpdate();
            input.requestCullingUpdate();
        }

        int faceIdx = nbt.getByteOr("face", (byte) -1);
        Direction face = faceIdx == -1 ? null : Direction.from3DDataValue(faceIdx);
        if (collapsedFace != face)
        {
            collapsedFace = face;

            needUpdate = true;
        }

        return needUpdate;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider)
    {
        CompoundTag nbt = super.getUpdateTag(provider);
        nbt.putInt("offsets", packedOffsets);
        nbt.putByte("face", (byte) (collapsedFace == null ? -1 : collapsedFace.get3DDataValue()));
        return nbt;
    }

    @Override
    public void handleUpdateTag(CompoundTag nbt, HolderLookup.Provider provider)
    {
        packedOffsets = nbt.getIntOr("offsets", 0);

        int face = nbt.getByteOr("face", (byte) -1);
        collapsedFace = face == -1 ? null : Direction.from3DDataValue(face);

        super.handleUpdateTag(nbt, provider);
    }

    @Override
    protected Optional<AuxBlueprintData<?>> collectAuxBlueprintData()
    {
        return Optional.of(new CollapsibleBlockData(collapsedFace, packedOffsets));
    }

    @Override
    protected void applyAuxDataFromBlueprint(AuxBlueprintData<?> auxData)
    {
        if (auxData instanceof CollapsibleBlockData(NullableDirection face, int offsets))
        {
            packedOffsets = offsets;
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag)
    {
        super.removeComponentsFromTag(tag);
        tag.remove("offsets");
        tag.remove("face");
    }

    @Override
    protected void collectMiscComponents(DataComponentMap.Builder builder)
    {
        builder.set(FBContent.DC_TYPE_COLLAPSIBLE_BLOCK_DATA.value(), new CollapsibleBlockData(packedOffsets));

        BlockState state = getBlockState();
        BlockItemStateProperties stateProperties = BlockItemStateProperties.EMPTY
                .with(PropertyHolder.NULLABLE_FACE, state)
                .with(PropertyHolder.ROTATE_SPLIT_LINE, state);
        builder.set(DataComponents.BLOCK_STATE, stateProperties);
    }

    @Override
    protected void applyMiscComponents(DataComponentGetter input)
    {
        CollapsibleBlockData blockData = input.get(FBContent.DC_TYPE_COLLAPSIBLE_BLOCK_DATA.value());
        if (blockData != null)
        {
            packedOffsets = blockData.offsets();
        }
    }

    @Override
    public void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.saveAdditional(nbt, provider);
        nbt.putInt("offsets", packedOffsets);
        nbt.putInt("face", collapsedFace == null ? -1 : collapsedFace.get3DDataValue());
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.loadAdditional(nbt, provider);
        packedOffsets = nbt.getIntOr("offsets", 0);
        int face = nbt.getIntOr("face", -1);
        collapsedFace = face == -1 ? null : Direction.from3DDataValue(face);
    }

    public static byte[] unpackOffsets(int packed)
    {
        byte[] offsets = new byte[4];

        for (int i = 0; i < 4; i++)
        {
            offsets[i] = (byte) (packed >> (i * 5) & 0x1F);
        }

        return offsets;
    }
}
