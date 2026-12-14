package xfacthd.framedblocks.common.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.camo.*;
import xfacthd.framedblocks.api.camo.empty.EmptyCamoContainer;
import xfacthd.framedblocks.api.util.CamoList;
import xfacthd.framedblocks.common.FBContent;

import java.util.*;

public final class CamoApplicationRecipe extends CustomRecipe
{
    public static final MapCodec<CamoApplicationRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(CamoApplicationRecipe::category),
            Ingredient.CODEC_NONEMPTY.fieldOf("copy_tool").forGetter(CamoApplicationRecipe::getCopyTool)
    ).apply(inst, CamoApplicationRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, CamoApplicationRecipe> STREAM_CODEC = StreamCodec.composite(
            CraftingBookCategory.STREAM_CODEC,
            CamoApplicationRecipe::category,
            Ingredient.CONTENTS_STREAM_CODEC,
            CamoApplicationRecipe::getCopyTool,
            CamoApplicationRecipe::new
    );

    private final Ingredient copyTool;

    public CamoApplicationRecipe(CraftingBookCategory category, Ingredient copyTool)
    {
        super(category);
        this.copyTool = copyTool;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level)
    {
        TrimmedGrid input = TrimmedGrid.of(container);
        if (input.width() != 2 || input.height() != 2 || !copyTool.test(input.getItem(1, 0))) return false;

        ItemStack blockStack = input.getItem(0, 0);
        if (!(blockStack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof IFramedBlock block))
        {
            return false;
        }

        ItemStack camoOneStack = input.getItem(0, 1);
        boolean camoOne = false;
        if (!camoOneStack.isEmpty())
        {
            CamoContainerFactory<?> factoryOne = CamoContainerHelper.findCamoFactory(camoOneStack);
            if (factoryOne == null || !factoryOne.canApplyInCraftingRecipe(camoOneStack))
            {
                return false;
            }
            camoOne = true;
        }

        ItemStack camoTwoStack = input.getItem(1, 1);
        boolean camoTwo = false;
        if (!camoTwoStack.isEmpty())
        {
            CamoContainerFactory<?> factoryTwo = CamoContainerHelper.findCamoFactory(camoTwoStack);
            if (factoryTwo == null || !factoryTwo.canApplyInCraftingRecipe(camoTwoStack))
            {
                return false;
            }
            camoTwo = true;
        }

        boolean doubleBlock = block.getBlockType().consumesTwoCamosInCamoApplicationRecipe();
        return doubleBlock ? (camoOne || camoTwo) : (camoOne ^ camoTwo);
    }

    @Override
    public ItemStack assemble(CraftingContainer container, HolderLookup.Provider registries)
    {
        TrimmedGrid input = TrimmedGrid.of(container);
        if (input.width() != 2 || input.height() != 2 || !copyTool.test(input.getItem(1, 0))) return ItemStack.EMPTY;

        ItemStack blockStack = input.getItem(0, 0);
        if (!(blockStack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof IFramedBlock block))
        {
            return ItemStack.EMPTY;
        }

        List<CamoContainer<?, ?>> camos = new ArrayList<>(2);

        ItemStack camoOneStack = input.getItem(0, 1);
        if (!camoOneStack.isEmpty())
        {
            CamoContainerFactory<?> factoryOne = CamoContainerHelper.findCamoFactory(camoOneStack);
            if (factoryOne == null || !factoryOne.canApplyInCraftingRecipe(camoOneStack))
            {
                return ItemStack.EMPTY;
            }
            camos.add(factoryOne.applyCamoInCraftingRecipe(camoOneStack));
        }
        else if (block.getBlockType().consumesTwoCamosInCamoApplicationRecipe())
        {
            camos.add(EmptyCamoContainer.EMPTY);
        }

        ItemStack camoTwoStack = input.getItem(1, 1);
        if (!camoTwoStack.isEmpty())
        {
            CamoContainerFactory<?> factoryTwo = CamoContainerHelper.findCamoFactory(camoTwoStack);
            if (factoryTwo == null || !factoryTwo.canApplyInCraftingRecipe(camoTwoStack))
            {
                return ItemStack.EMPTY;
            }
            camos.add(factoryTwo.applyCamoInCraftingRecipe(camoTwoStack));
        }

        ItemStack result = blockStack.copyWithCount(1);
        result.set(FBContent.DC_TYPE_CAMO_LIST.value(), CamoList.of(camos));
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container)
    {
        NonNullList<ItemStack> remaining = super.getRemainingItems(container);
        TrimmedGrid input = TrimmedGrid.of(container);
        if (remaining.get(input.index(1, 0)).isEmpty())
        {
            remaining.set(input.index(1, 0), input.getItem(1, 0).copy());
        }

        ItemStack camoOneStack = input.getItem(0, 1);
        if (!camoOneStack.isEmpty())
        {
            CamoContainerFactory<?> factoryOne = CamoContainerHelper.findCamoFactory(camoOneStack);
            remaining.set(input.index(0, 1), Objects.requireNonNull(factoryOne).getCraftingRemainder(camoOneStack));
        }

        ItemStack camoTwoStack = input.getItem(1, 1);
        if (!camoTwoStack.isEmpty())
        {
            CamoContainerFactory<?> factoryTwo = CamoContainerHelper.findCamoFactory(camoTwoStack);
            remaining.set(input.index(1, 1), Objects.requireNonNull(factoryTwo).getCraftingRemainder(camoTwoStack));
        }

        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width >= 2 && height >= 2;
    }

    public Ingredient getCopyTool()
    {
        return copyTool;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return FBContent.RECIPE_SERIALIZER_APPLY_CAMO.value();
    }

    /** Bounding box of the used slots, what CraftingInput provides since 1.21 */
    private record TrimmedGrid(CraftingContainer container, int left, int top, int width, int height)
    {
        static TrimmedGrid of(CraftingContainer container)
        {
            int left = container.getWidth();
            int top = container.getHeight();
            int right = -1;
            int bottom = -1;
            for (int y = 0; y < container.getHeight(); y++)
            {
                for (int x = 0; x < container.getWidth(); x++)
                {
                    if (container.getItem(x + y * container.getWidth()).isEmpty()) continue;

                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x);
                    bottom = Math.max(bottom, y);
                }
            }
            return new TrimmedGrid(container, left, top, right - left + 1, bottom - top + 1);
        }

        int index(int x, int y)
        {
            return left + x + (top + y) * container.getWidth();
        }

        ItemStack getItem(int x, int y)
        {
            return container.getItem(index(x, y));
        }
    }
}
