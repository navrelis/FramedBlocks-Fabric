package io.github.xfacthd.framedblocks.common.crafting.saw;

import io.github.xfacthd.framedblocks.api.block.IBlockType;
import io.github.xfacthd.framedblocks.api.util.FramedConstants;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.platform.Platform;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import io.github.xfacthd.framedblocks.common.net.payload.clientbound.ClientboundSawRecipesPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FramingSawRecipeCache
{
    private static final FramingSawRecipeCache SERVER_INSTANCE = new FramingSawRecipeCache();
    private static final FramingSawRecipeCache CLIENT_INSTANCE = new FramingSawRecipeCache();

    private final List<RecipeHolder<FramingSawRecipe>> recipes = new ArrayList<>();
    private final List<RecipeHolder<FramingSawRecipe>> recipesView = Collections.unmodifiableList(recipes);
    private final Map<Item, RecipeHolder<FramingSawRecipe>> recipesByResult = new IdentityHashMap<>();
    private final Map<Item, RecipeHolder<FramingSawRecipe>> recipesWithAdditives = new IdentityHashMap<>();
    private final Reference2IntMap<Item> materialValues = new Reference2IntOpenHashMap<>();
    private boolean recipesPopulated = false;

    private void update(Collection<RecipeHolder<FramingSawRecipe>> allRecipes)
    {
        clear();

        recipes.addAll(allRecipes);
        recipes.sort(FramingSawRecipeCache::sortRecipes);

        recipes.forEach(holder ->
        {
            FramingSawRecipe recipe = holder.value();
            ItemStack result = recipe.getResult();
            int materialValue = recipe.getMaterialAmount();
            materialValues.put(result.getItem(), materialValue / result.getCount());
        });

        // Remove disabled recipes after extracting material values
        recipes.removeIf(h -> h.value().isDisabled());

        recipes.forEach(holder ->
        {
            FramingSawRecipe recipe = holder.value();

            ItemStack result = recipe.getResult();
            recipesByResult.put(result.getItem(), holder);

            if (!recipe.getAdditives().isEmpty())
            {
                recipesWithAdditives.put(result.getItem(), holder);
            }
        });

        recipesPopulated = true;
    }

    public void clear()
    {
        recipesPopulated = false;
        recipes.clear();
        recipesByResult.clear();
        recipesWithAdditives.clear();
        materialValues.clear();
    }

    public boolean isPopulated()
    {
        return recipesPopulated;
    }

    public List<RecipeHolder<FramingSawRecipe>> getRecipes()
    {
        return recipesView;
    }

    @Nullable
    public RecipeHolder<FramingSawRecipe> findRecipeFor(ItemStack result)
    {
        return recipesByResult.get(result.getItem());
    }

    public Set<Item> getKnownItems()
    {
        return materialValues.keySet();
    }

    public int getMaterialValue(Item item)
    {
        return materialValues.getOrDefault(item, -1);
    }

    public boolean containsAdditive(Item item)
    {
        return recipesWithAdditives.containsKey(item);
    }

    public List<RecipeHolder<FramingSawRecipe>> getRecipesWithAdditive(ItemStack additive)
    {
        return recipesWithAdditives.values()
                .stream()
                .filter(recipe -> recipe.value().getAdditives()
                        .stream()
                        .map(FramingSawRecipeAdditive::ingredient)
                        .anyMatch(ing -> ing.test(additive))
                )
                .toList();
    }



    public static FramingSawRecipeCache get(boolean client)
    {
        return client ? CLIENT_INSTANCE : SERVER_INSTANCE;
    }

    /** Receives all synchronized recipes before the client cache is updated */
    public static final List<Consumer<List<RecipeHolder<?>>>> CLIENT_LISTENERS = new ArrayList<>();

    public static void init()
    {
        // Replaces OnDatapackSyncEvent#sendRecipes(), vanilla does not synchronize recipes to clients
        PayloadTypeRegistry.playS2C().register(ClientboundSawRecipesPayload.TYPE, ClientboundSawRecipesPayload.CODEC);
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) ->
        {
            if (ServerPlayNetworking.canSend(player, ClientboundSawRecipesPayload.TYPE))
            {
                ServerPlayNetworking.send(player, ClientboundSawRecipesPayload.of(player.level().getServer()));
            }
        });
        // Replaces AddServerReloadListenersEvent, the recipes are only available once the server and its resources exist
        ServerLifecycleEvents.SERVER_STARTING.register(FramingSawRecipeCache::onServerStarting);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(FramingSawRecipeCache::onDataPackReloaded);
        if (Platform.isClient())
        {
            ClientHooks.init();
        }
    }

    private static void onServerStarting(MinecraftServer server)
    {
        updateServer(server);
    }

    private static void onDataPackReloaded(MinecraftServer server, CloseableResourceManager resourceManager, boolean success)
    {
        if (success)
        {
            updateServer(server);
        }
    }

    private static void updateServer(MinecraftServer server)
    {
        RecipeType<FramingSawRecipe> type = FBContent.RECIPE_TYPE_FRAMING_SAW_RECIPE.value();
        List<RecipeHolder<FramingSawRecipe>> holders = new ArrayList<>();
        for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes())
        {
            if (holder.value().getType() == type)
            {
                //noinspection unchecked
                holders.add((RecipeHolder<FramingSawRecipe>) holder);
            }
        }
        SERVER_INSTANCE.update(holders);
    }

    private static int sortRecipes(RecipeHolder<FramingSawRecipe> holder1, RecipeHolder<FramingSawRecipe> holder2)
    {
        FramingSawRecipe r1 = holder1.value();
        FramingSawRecipe r2 = holder2.value();
        return sortRecipes(r1.getResult(), r2.getResult(), r1.getResultType(), r2.getResultType());
    }

    public static int sortRecipes(ItemStack resultOne, ItemStack resultTwo, IBlockType typeOne, IBlockType typeTwo)
    {
        String ns1 = BuiltInRegistries.ITEM.getKey(resultOne.getItem()).getNamespace();
        String ns2 = BuiltInRegistries.ITEM.getKey(resultTwo.getItem()).getNamespace();

        if (!ns1.equals(ns2))
        {
            if (ns1.equals(FramedConstants.MOD_ID))
            {
                return -1;
            }
            if (ns2.equals(FramedConstants.MOD_ID))
            {
                return 1;
            }
            return ns1.compareTo(ns2);
        }

        // Assume that items from the same namespace use the same IBlockType implementation and are therefore comparable
        return typeOne.compareTo(typeTwo);
    }



    // Isolated in a nested class to keep the client-only event class from being loaded on a dedicated server
    private static final class ClientHooks
    {
        private static void init()
        {
            // Replaces RecipesReceivedEvent
            ClientPlayNetworking.registerGlobalReceiver(ClientboundSawRecipesPayload.TYPE, (payload, context) ->
            {
                CLIENT_LISTENERS.forEach(listener -> listener.accept(payload.recipes()));
                CLIENT_INSTANCE.update(payload.sawRecipes());
            });
        }
    }
}
