package io.github.xfacthd.framedblocks.common.net.payload.clientbound;

import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.crafting.camo.CamoApplicationRecipe;
import io.github.xfacthd.framedblocks.common.crafting.saw.FramingSawRecipe;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/** The framing saw recipes and the camo application recipe, which vanilla does not send to clients */
public record ClientboundSawRecipesPayload(List<RecipeHolder<?>> recipes) implements CustomPacketPayload
{
    public static final Type<ClientboundSawRecipesPayload> TYPE = new Type<>(Utils.id("saw_recipes"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSawRecipesPayload> CODEC = RecipeHolder.STREAM_CODEC
            .apply(ByteBufCodecs.list())
            .map(ClientboundSawRecipesPayload::new, ClientboundSawRecipesPayload::recipes);

    public static ClientboundSawRecipesPayload of(MinecraftServer server)
    {
        return new ClientboundSawRecipesPayload(List.copyOf(server.getRecipeManager()
                .getRecipes()
                .stream()
                .filter(h -> h.value().getType() == FBContent.RECIPE_TYPE_FRAMING_SAW_RECIPE.value() || h.value() instanceof CamoApplicationRecipe)
                .toList()));
    }

    @SuppressWarnings("unchecked")
    public List<RecipeHolder<FramingSawRecipe>> sawRecipes()
    {
        return recipes.stream()
                .filter(h -> h.value() instanceof FramingSawRecipe)
                .map(h -> (RecipeHolder<FramingSawRecipe>) h)
                .toList();
    }

    @Override
    public Type<ClientboundSawRecipesPayload> type()
    {
        return TYPE;
    }
}
