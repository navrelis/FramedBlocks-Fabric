package io.github.xfacthd.framedblocks.platform.client;

import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.client.model.item.FramedBlockItemModel;
import io.github.xfacthd.framedblocks.client.model.item.TankItemModel;
import io.github.xfacthd.framedblocks.client.model.item.property.BlueprintProperty;
import io.github.xfacthd.framedblocks.client.model.unbaked.FramedBlockModelDefinition;
import io.github.xfacthd.framedblocks.client.render.item.TankItemRenderer;
import io.github.xfacthd.framedblocks.client.render.item.BannerItemRenderer;
import io.github.xfacthd.framedblocks.platform.client.event.WorldRenderBridge;
import io.github.xfacthd.framedblocks.platform.model.CustomBlockModelDefinitions;
import io.github.xfacthd.framedblocks.platform.model.FramedModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderers;

/**
 * Entry point of the rendering lanes (model loading and wrapping, block entity rendering, item models), called from
 * {@code FBClient#onInitializeClient()} after the add-on event listeners were registered.
 * <p>
 * Each lane owns exactly one hook method below and only edits its body: {@link #initRenderingCore()} (N-B1),
 * {@link #initItemModels()} (N-B2), {@link #initWorldRendering()} (N-B3).
 * <p>
 * Owner: N-B1 (N-B2 and N-B3 for item models and overlays/outlines/ghost/debug rendering)
 */
public final class RenderingSetup
{
    public static void init()
    {
        initRenderingCore();
        initItemModels();
        initWorldRendering();
    }

    /**
     * N-B1: blockstate definition type, model loading plugin (wrapping, standalone models, baking-completed event)
     */
    private static void initRenderingCore()
    {
        CustomBlockModelDefinitions.register(Utils.id("wrapper"), FramedBlockModelDefinition.CODEC);
        ModelLoadingPlugin.register(FramedModelLoadingPlugin.INSTANCE);
    }

    /**
     * N-B2: item model types, item tint sources, special item renderers.
     * <p>
     * Vanilla's type registries for item models, conditional/select properties, tint sources and special renderers
     * are private static ID mappers without Fabric API, they are written to through the access widener. The mappers are
     * late bound, entries added here are picked up by the item definition codecs when the resources are (re)loaded
     * <p>
     * FramedBlocks has no item tint sources and no select properties of its own (framed items are tinted by the
     * {@code DynamicItemTintProvider}s of {@code framedblocks_fabric:block}), the mappers of
     * {@code ItemTintSources} and {@code SelectItemModelProperties} are widened for add-ons and further extension
     */
    private static void initItemModels()
    {
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ITEM_MODEL_TYPE, FramedBlockItemModel.Unbaked.ID, FramedBlockItemModel.Unbaked.CODEC);
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ITEM_MODEL_TYPE, TankItemModel.Unbaked.ID, TankItemModel.Unbaked.CODEC);
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, BlueprintProperty.HAS_DATA, BlueprintProperty.TYPE);
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, TankItemRenderer.Unbaked.ID, TankItemRenderer.Unbaked.CODEC);
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, BannerItemRenderer.Unbaked.ID, BannerItemRenderer.Unbaked.CODEC);
    }

    /**
     * N-B3: Fabric world render event bridges (outlines, collapsible indicator, ghost block, debug renderers),
     * overlay generation, render pipelines, sprite sources, particles
     */
    private static void initWorldRendering()
    {
        WorldRenderBridge.init();
    }

    private RenderingSetup() { }
}
