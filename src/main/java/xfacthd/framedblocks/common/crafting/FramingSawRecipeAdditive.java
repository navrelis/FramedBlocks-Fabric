package xfacthd.framedblocks.common.crafting;

import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;
import com.google.common.base.Preconditions;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public record FramingSawRecipeAdditive(Ingredient ingredient, int count)
{
    public static final Codec<FramingSawRecipeAdditive> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Ingredient.CODEC_NONEMPTY.comapFlatMap(
                    ingredient -> ingredient.getCustomIngredient() == null
                            ? DataResult.success(ingredient)
                            : DataResult.error(() -> "Custom ingredients are not supported"),
                    ingredient -> ingredient
            ).fieldOf("ingredient").forGetter(FramingSawRecipeAdditive::ingredient),
            ExtraCodecs.POSITIVE_INT.fieldOf("count").forGetter(FramingSawRecipeAdditive::count)
    ).apply(inst, FramingSawRecipeAdditive::new));

    public FramingSawRecipeAdditive
    {
        Preconditions.checkArgument(ingredient != null, "Additive ingredient must be non-null");
        Preconditions.checkArgument(count > 0, "Additive count must be greater than 0");
    }

    public static FramingSawRecipeAdditive of(TagKey<Item> tag)
    {
        return of(tag, 1);
    }

    public static FramingSawRecipeAdditive of(TagKey<Item> tag, int count)
    {
        return new FramingSawRecipeAdditive(Ingredient.of(tag), count);
    }

    public static FramingSawRecipeAdditive of(ItemLike item)
    {
        return of(item, 1);
    }

    public static FramingSawRecipeAdditive of(ItemLike item, int count)
    {
        return new FramingSawRecipeAdditive(Ingredient.of(item), count);
    }
}
