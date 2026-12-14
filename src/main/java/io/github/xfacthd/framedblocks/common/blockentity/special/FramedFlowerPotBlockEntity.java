package io.github.xfacthd.framedblocks.common.blockentity.special;

import io.github.xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import io.github.xfacthd.framedblocks.api.block.blockentity.NetworkValueInput;
import io.github.xfacthd.framedblocks.api.blueprint.BlueprintData;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.data.component.PottedFlower;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import io.github.xfacthd.framedblocks.platform.model.ModelProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

public class FramedFlowerPotBlockEntity extends FramedBlockEntity
{
    public static final ModelProperty<Block> FLOWER_BLOCK = new ModelProperty<>();

    private Block flowerBlock = Blocks.AIR;

    public FramedFlowerPotBlockEntity(BlockPos pos, BlockState state)
    {
        super(FBContent.BE_TYPE_FRAMED_FLOWER_POT.value(), pos, state);
    }

    public void setFlowerBlock(Block flowerBlock)
    {
        if (flowerBlock != this.flowerBlock)
        {
            this.flowerBlock = flowerBlock;

            setChangedWithoutSignalUpdate();
            level().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public boolean hasFlowerBlock()
    {
        return flowerBlock != Blocks.AIR;
    }

    public Block getFlowerBlock()
    {
        return flowerBlock;
    }

    @Override
    public void addAdditionalDrops(Consumer<ItemStack> drops, boolean dropCamo)
    {
        super.addAdditionalDrops(drops, dropCamo);
        if (flowerBlock != Blocks.AIR)
        {
            drops.accept(new ItemStack(flowerBlock));
        }
    }

    @Override
    protected void attachAdditionalModelData(ModelData.Builder builder)
    {
        builder.with(FLOWER_BLOCK, flowerBlock);
    }

    @Override
    protected void writeToDataPacket(CompoundTag nbt, HolderLookup.Provider lookupProvider)
    {
        super.writeToDataPacket(nbt, lookupProvider);
        nbt.putString("flower", BuiltInRegistries.BLOCK.getKey(flowerBlock).toString());
    }

    @Override
    protected boolean readFromDataPacket(CompoundTag nbt, HolderLookup.Provider lookupProvider)
    {
        Block flower = BuiltInRegistries.BLOCK.getValue(ResourceLocation.parse(nbt.getStringOr("flower", "")));

        boolean update = flower != flowerBlock;
        if (update)
        {
            flowerBlock = flower;
        }

        return super.readFromDataPacket(nbt, lookupProvider) || update;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider)
    {
        CompoundTag nbt = super.getUpdateTag(provider);

        nbt.putString("flower", BuiltInRegistries.BLOCK.getKey(flowerBlock).toString());

        return nbt;
    }

    @Override
    public void handleUpdateTag(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.handleUpdateTag(nbt, provider);

        Block flower = BuiltInRegistries.BLOCK.getValue(ResourceLocation.parse(nbt.getStringOr("flower", "")));
        if (flower != flowerBlock)
        {
            flowerBlock = flower;
            input.requestRenderUpdate();
        }
    }

    @Override
    protected BlueprintData appendCustomBlueprintData(BlueprintData blueprintData)
    {
        return blueprintData.withCustomData(FBContent.DC_TYPE_POTTED_FLOWER, new PottedFlower(flowerBlock));
    }

    @Override
    @SuppressWarnings("DeconstructionCanBeUsed") // IDEA is broken
    protected void applyCustomDataFromBlueprint(TypedDataComponent<?> auxData)
    {
        if (auxData.value() instanceof PottedFlower flower && !flower.isEmpty())
        {
            flowerBlock = flower.flower();
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag)
    {
        super.removeComponentsFromTag(tag);
        tag.remove("flower");
    }

    @Override
    protected void collectMiscComponents(DataComponentMap.Builder builder)
    {
        if (hasFlowerBlock())
        {
            builder.set(FBContent.DC_TYPE_POTTED_FLOWER.value(), new PottedFlower(flowerBlock));
        }
    }

    @Override
    protected void applyMiscComponents(DataComponentGetter input)
    {
        PottedFlower flower = input.getOrDefault(FBContent.DC_TYPE_POTTED_FLOWER.value(), PottedFlower.EMPTY);
        if (!flower.isEmpty())
        {
            flowerBlock = flower.flower();
        }
    }

    @Override
    public void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        nbt.putString("flower", BuiltInRegistries.BLOCK.getKey(flowerBlock).toString());
        super.saveAdditional(nbt, provider);
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        super.loadAdditional(nbt, provider);
        flowerBlock = BuiltInRegistries.BLOCK.getValue(ResourceLocation.tryParse(nbt.getStringOr("flower", "")));
    }
}
