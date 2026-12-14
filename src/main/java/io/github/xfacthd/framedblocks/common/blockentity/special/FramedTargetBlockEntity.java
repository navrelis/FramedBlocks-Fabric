package io.github.xfacthd.framedblocks.common.blockentity.special;

import io.github.xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import io.github.xfacthd.framedblocks.api.block.blockentity.NetworkValueInput;
import io.github.xfacthd.framedblocks.api.blueprint.BlueprintData;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.data.component.TargetColor;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import io.github.xfacthd.framedblocks.platform.model.ModelProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public class FramedTargetBlockEntity extends FramedBlockEntity
{
    public static final DyeColor DEFAULT_COLOR = DyeColor.RED;
    public static final ModelProperty<DyeColor> COLOR_PROPERTY = new ModelProperty<>();

    private DyeColor overlayColor = DEFAULT_COLOR;

    public FramedTargetBlockEntity(BlockPos pos, BlockState state)
    {
        super(FBContent.BE_TYPE_FRAMED_TARGET.value(), pos, state);
    }

    public boolean setOverlayColor(DyeColor overlayColor)
    {
        if (this.overlayColor != overlayColor)
        {
            if (!level().isClientSide())
            {
                this.overlayColor = overlayColor;

                level().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
                setChangedWithoutSignalUpdate();
            }

            return true;
        }
        return false;
    }

    public int getOverlayColor()
    {
        return overlayColor.getTextColor();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider)
    {
        CompoundTag tag = super.getUpdateTag(provider);
        tag.putInt("overlay_color", overlayColor.getId());
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.handleUpdateTag(nbt, provider);
        overlayColor = DyeColor.byId(nbt.getIntOr("overlay_color", DEFAULT_COLOR.getId()));
    }

    @Override
    protected void writeToDataPacket(CompoundTag tag, HolderLookup.Provider lookupProvider)
    {
        super.writeToDataPacket(tag, lookupProvider);
        tag.putInt("overlay_color", overlayColor.getId());
    }

    @Override
    protected boolean readFromDataPacket(CompoundTag nbt, HolderLookup.Provider lookupProvider)
    {
        boolean colored = false;
        if (nbt.contains("overlay_color"))
        {
            DyeColor color = DyeColor.byId(nbt.getIntOr("overlay_color", DEFAULT_COLOR.getId()));
            if (overlayColor != color)
            {
                overlayColor = color;
                input.requestRenderUpdate();
            }
        }
        return super.readFromDataPacket(nbt, lookupProvider) || colored;
    }

    @Override
    protected BlueprintData appendCustomBlueprintData(BlueprintData blueprintData)
    {
        return blueprintData.withCustomData(FBContent.DC_TYPE_TARGET_COLOR, new TargetColor(overlayColor));
    }

    @Override
    protected void applyCustomDataFromBlueprint(TypedDataComponent<?> auxData)
    {
        if (auxData.value() instanceof TargetColor(DyeColor color))
        {
            overlayColor = color;
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag)
    {
        super.removeComponentsFromTag(tag);
        tag.remove("overlay_color");
    }

    @Override
    protected void collectMiscComponents(DataComponentMap.Builder builder)
    {
        builder.set(FBContent.DC_TYPE_TARGET_COLOR.value(), new TargetColor(overlayColor));
    }

    @Override
    protected void applyMiscComponents(DataComponentGetter input)
    {
        TargetColor color = input.getOrDefault(FBContent.DC_TYPE_TARGET_COLOR.value(), TargetColor.DEFAULT);
        overlayColor = color.color();
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider provider)
    {
        super.saveAdditional(tag, provider);
        tag.putInt("overlay_color", overlayColor.getId());
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider provider)
    {
        super.loadAdditional(tag, provider);
        overlayColor = DyeColor.byId(tag.getIntOr("overlay_color", DEFAULT_COLOR.getId()));
    }
}
