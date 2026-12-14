package io.github.xfacthd.framedblocks.client.model;

import io.github.xfacthd.framedblocks.api.model.wrapping.MaterialLookup;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.client.util.CacheCleaner;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public final class RuntimeMaterialBaker extends MaterialBaker implements MaterialLookup
{
    public static final Identifier LISTENER_ID = Utils.id("runtime_material_baker");
    @Nullable
    private static RuntimeMaterialBaker instance = null;

    private final SpriteLoader.Preparations blockAtlas;

    private RuntimeMaterialBaker(SpriteLoader.Preparations blockAtlas)
    {
        super(blockAtlas.missing());
        this.blockAtlas = blockAtlas;
    }

    public static RuntimeMaterialBaker getInstance()
    {
        return Objects.requireNonNull(instance, "RuntimeMaterialBaker not ready!");
    }

    @Override
    public Material.Baked getMaterial(Material material)
    {
        return get(material, () -> "");
    }

    @Override
    protected Material.@Nullable Baked bake(Material material)
    {
        return bakeForAtlas(material, blockAtlas);
    }

    public static CompletableFuture<Void> reload(
            PreparableReloadListener.SharedState currentReload,
            @SuppressWarnings("unused") Executor taskExecutor,
            PreparableReloadListener.PreparationBarrier preparationBarrier,
            Executor reloadExecutor
    )
    {
        return currentReload.get(AtlasManager.PENDING_STITCH)
                .get(AtlasIds.BLOCKS)
                .thenCompose(preparationBarrier::wait)
                .thenAcceptAsync(atlas -> instance = new RuntimeMaterialBaker(atlas), reloadExecutor);
    }

    public static void clear(CacheCleaner.Reason reason)
    {
        if (reason == CacheCleaner.Reason.MANUAL && instance != null)
        {
            // The vanilla cache is private, a new baker starts with an empty one
            instance = new RuntimeMaterialBaker(instance.blockAtlas);
        }
    }
}
