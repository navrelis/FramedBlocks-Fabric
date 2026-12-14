package io.github.xfacthd.framedblocks.common.compat.jei.camo;

import com.mojang.serialization.MapCodec;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.stream.Stream;

/**
 * Fabric replacement of the NeoForge {@code ICustomIngredient}/{@code IngredientType} pair. Only used to carry the
 * placeholder slots of the camo application display through the vanilla {@code Ingredient} type, never part of a real
 * recipe. The serializer is registered unconditionally in {@code FBContent#registerAll()} (the record does not touch
 * any JEI class)
 */
public record JeiCamoApplicationDummyIngredient(DummyIngredientType dummyType) implements CustomIngredient
{
    public static final MapCodec<JeiCamoApplicationDummyIngredient> CODEC = DummyIngredientType.CODEC
            .xmap(JeiCamoApplicationDummyIngredient::new, JeiCamoApplicationDummyIngredient::dummyType)
            .fieldOf("dummy_type");
    public static final StreamCodec<ByteBuf, JeiCamoApplicationDummyIngredient> STREAM_CODEC = DummyIngredientType.STREAM_CODEC
            .map(JeiCamoApplicationDummyIngredient::new, JeiCamoApplicationDummyIngredient::dummyType);
    public static final CustomIngredientSerializer<JeiCamoApplicationDummyIngredient> SERIALIZER = new CustomIngredientSerializer<>()
    {
        private static final ResourceLocation ID = Utils.id("jei_camo_dummy");

        @Override
        public ResourceLocation getIdentifier()
        {
            return ID;
        }

        @Override
        public MapCodec<JeiCamoApplicationDummyIngredient> getCodec()
        {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, JeiCamoApplicationDummyIngredient> getPacketCodec()
        {
            return STREAM_CODEC.cast();
        }
    };

    @Override
    public boolean test(ItemStack stack)
    {
        return false;
    }

    @Override
    public Stream<Holder<Item>> getMatchingItems()
    {
        return Stream.empty();
    }

    @Override
    public boolean requiresTesting()
    {
        return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer()
    {
        return SERIALIZER;
    }

    @Override
    public SlotDisplay toDisplay()
    {
        return SlotDisplay.Empty.INSTANCE;
    }
}
