package xfacthd.framedblocks.common.crafting;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipeCodecs;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.ArrayList;
import java.util.List;

public final class FramingSawRecipeSerializer implements RecipeSerializer<FramingSawRecipe>
{
    private static final Codec<FramingSawRecipe> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("material").forGetter(FramingSawRecipe::getMaterialAmount),
            ExtraCodecs.strictOptionalField(
                    ExtraCodecs.validate(FramingSawRecipeAdditive.CODEC.listOf(), list -> list.size() > FramingSawRecipe.MAX_ADDITIVE_COUNT
                            ? DataResult.error(() -> "More than 3 additives are not supported")
                            : DataResult.success(list)
                    ),
                    "additives",
                    List.of()
            ).forGetter(FramingSawRecipe::getAdditives),
            CraftingRecipeCodecs.ITEMSTACK_OBJECT_CODEC.fieldOf("result").forGetter(FramingSawRecipe::getResult),
            ExtraCodecs.strictOptionalField(Codec.BOOL, "disabled", false).forGetter(FramingSawRecipe::isDisabled)
    ).apply(inst, FramingSawRecipe::new));

    @Override
    public Codec<FramingSawRecipe> codec()
    {
        return CODEC;
    }

    @Override
    public FramingSawRecipe fromNetwork(FriendlyByteBuf buffer)
    {
        int material = buffer.readInt();

        int count = buffer.readInt();
        List<FramingSawRecipeAdditive> additives = new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            Ingredient additive = Ingredient.fromNetwork(buffer);
            int additiveCount = buffer.readInt();
            additives.add(new FramingSawRecipeAdditive(additive, additiveCount));
        }

        ItemStack result = buffer.readItem();
        boolean disabled = buffer.readBoolean();

        return new FramingSawRecipe(material, additives, result, disabled);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, FramingSawRecipe recipe)
    {
        buffer.writeInt(recipe.getMaterialAmount());

        List<FramingSawRecipeAdditive> additives = recipe.getAdditives();
        buffer.writeInt(additives.size());
        for (FramingSawRecipeAdditive additive : additives)
        {
            additive.ingredient().toNetwork(buffer);
            buffer.writeInt(additive.count());
        }

        buffer.writeItem(recipe.getResult());
        buffer.writeBoolean(recipe.isDisabled());
    }

}
