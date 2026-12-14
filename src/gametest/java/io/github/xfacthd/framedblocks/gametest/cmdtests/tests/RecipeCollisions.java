package io.github.xfacthd.framedblocks.gametest.cmdtests.tests;

import com.google.common.base.Stopwatch;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.apache.commons.lang3.mutable.MutableInt;
import io.github.xfacthd.framedblocks.api.util.FramedConstants;
import io.github.xfacthd.framedblocks.gametest.cmdtests.SpecialTestCommand;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class RecipeCollisions
{
    public static final String NAME = "RecipeCollisions";
    private static final String MSG_PREFIX = "[" + NAME + "] ";
    private static final String PROGRESS_MSG = MSG_PREFIX + "%,d";
    private static final String RESULT_MSG = MSG_PREFIX + "Tested %,d combinations in %dms. ";

    @SuppressWarnings("unchecked")
    public static void checkForRecipeCollisions(CommandContext<CommandSourceStack> ctx, Consumer<Component> msgQueueAppender)
    {
        ServerLevel level = ctx.getSource().getLevel();

        Stopwatch watch = Stopwatch.createStarted();

        RecipeManager recipeManager = level.recipeAccess();
        List<RecipeHolder<CraftingRecipe>> recipes = recipeManager.getRecipes()
                .stream()
                .filter(h -> h.id().location().getNamespace().equals(FramedConstants.MOD_ID))
                .filter(h -> h.value() instanceof CraftingRecipe)
                .map(h -> (RecipeHolder<CraftingRecipe>) h)
                .toList();

        Multimap<ResourceLocation, ResourceLocation> collisions = ArrayListMultimap.create();
        MutableInt combinations = new MutableInt(0);
        recipes.forEach(holder ->
        {
            CraftingRecipe recipe = holder.value();
            List<Optional<Ingredient>> ingredients = getIngredients(recipe);
            List<ItemStack> items = new ArrayList<>(Collections.nCopies(9, ItemStack.EMPTY));

            for (int x = 0; x < 3; x++)
            {
                for (int y = 0; y < 3; y++)
                {
                    int destIdx = x + (y * 3);
                    int srcIdx = destIdx;
                    if (recipe instanceof ShapedRecipe shaped)
                    {
                        if (x >= shaped.getWidth())
                        {
                            items.set(destIdx, ItemStack.EMPTY);
                            continue;
                        }

                        srcIdx = x + (y * shaped.getWidth());
                    }

                    Optional<Ingredient> ingredient = srcIdx < ingredients.size() ? ingredients.get(srcIdx) : Optional.empty();
                    if (ingredient.isPresent() && !ingredient.get().isEmpty())
                    {
                        items.set(destIdx, new ItemStack(ingredient.get().items().findFirst().orElseThrow()));
                    }
                    else
                    {
                        items.set(destIdx, ItemStack.EMPTY);
                    }
                }
            }
            CraftingInput input = CraftingInput.of(3, 3, items);

            recipes.stream()
                    .filter(other -> other.value() != recipe)
                    .forEach(other ->
                    {
                        if (other.value().matches(input, level))
                        {
                            collisions.put(holder.id().location(), other.id().location());
                        }

                        int value = combinations.incrementAndGet();
                        if (value % 1000000 == 0)
                        {
                            msgQueueAppender.accept(Component.literal(PROGRESS_MSG.formatted(value)));
                        }
                    });
        });

        watch.stop();
        long time = watch.elapsed(TimeUnit.MILLISECONDS);

        Component resultMsg = Component.literal("No collisions found");
        ChatFormatting color = ChatFormatting.DARK_GREEN;

        if (!collisions.isEmpty())
        {
            StringBuilder testResult = new StringBuilder("Found the following recipe collisions:");
            collisions.forEach((r1, r2) ->
                    testResult.append("\n\t%s collides with %s".formatted(r1, r2))
            );

            Component exportMsg = SpecialTestCommand.writeResultToFile("recipecollisions", testResult.toString());
            resultMsg = Component.literal("Found %d collisions. ".formatted(collisions.size())).append(exportMsg);
            color = ChatFormatting.DARK_RED;
        }

        resultMsg = Component.literal(RESULT_MSG.formatted(combinations.intValue(), time))
                .withStyle(color)
                .append(resultMsg);
        msgQueueAppender.accept(resultMsg);
    }

    /**
     * Shaped recipes keep the positions of their ingredients (including the empty slots), all other recipes only offer
     * the flat list of their ingredients
     */
    private static List<Optional<Ingredient>> getIngredients(CraftingRecipe recipe)
    {
        if (recipe instanceof ShapedRecipe shaped)
        {
            return shaped.getIngredients();
        }
        return recipe.placementInfo().ingredients().stream().map(Optional::of).toList();
    }



    private RecipeCollisions() { }
}
