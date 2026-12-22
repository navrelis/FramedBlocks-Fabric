package io.github.xfacthd.framedblocks.client;

import fuzs.forgeconfigapiport.fabric.neoforge.client.gui.ConfigurationScreen;
import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import io.github.xfacthd.framedblocks.api.block.IBlockType;
import com.mojang.datafixers.util.Pair;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.block.IFramedDoubleBlock;
import io.github.xfacthd.framedblocks.api.block.render.FramedClientBlockExtensions;
import io.github.xfacthd.framedblocks.api.block.render.FramedClientDoubleBlockExtensions;
import io.github.xfacthd.framedblocks.api.block.render.NullCullPredicate;
import io.github.xfacthd.framedblocks.api.ghost.RegisterGhostRenderBehavioursEvent;
import io.github.xfacthd.framedblocks.api.model.item.DoubleBlockItemModelInfo;
import io.github.xfacthd.framedblocks.api.model.item.ItemModelInfo;
import io.github.xfacthd.framedblocks.api.model.item.block.BlockItemModelProvider;
import io.github.xfacthd.framedblocks.api.model.item.block.RegisterBlockItemModelProvidersEvent;
import io.github.xfacthd.framedblocks.api.model.util.ModelUtils;
import io.github.xfacthd.framedblocks.api.model.wrapping.RegisterModelWrappersEvent;
import io.github.xfacthd.framedblocks.api.model.wrapping.WrapHelper;
import io.github.xfacthd.framedblocks.api.model.wrapping.statemerger.StateMerger;
import io.github.xfacthd.framedblocks.api.render.debug.AttachDebugRenderersEvent;
import io.github.xfacthd.framedblocks.api.render.outline.RegisterOutlineRenderersEvent;
import io.github.xfacthd.framedblocks.api.screen.overlay.RegisterBlockInteractOverlaysEvent;
import io.github.xfacthd.framedblocks.api.util.FramedConstants;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.client.data.BlockOutlineRenderers;
import io.github.xfacthd.framedblocks.client.data.GhostRenderBehaviours;
import io.github.xfacthd.framedblocks.client.data.extensions.block.*;
import io.github.xfacthd.framedblocks.client.model.FluidCubeModel;
import io.github.xfacthd.framedblocks.client.model.RuntimeMaterialBaker;
import io.github.xfacthd.framedblocks.client.model.baked.FramedBlockStateModel;
import io.github.xfacthd.framedblocks.client.model.geometry.cube.*;
import io.github.xfacthd.framedblocks.client.model.geometry.curved.*;
import io.github.xfacthd.framedblocks.client.model.geometry.door.*;
import io.github.xfacthd.framedblocks.client.model.geometry.interactive.*;
import io.github.xfacthd.framedblocks.client.model.geometry.pane.*;
import io.github.xfacthd.framedblocks.client.model.geometry.pillar.*;
import io.github.xfacthd.framedblocks.client.model.geometry.prism.*;
import io.github.xfacthd.framedblocks.client.model.geometry.rail.*;
import io.github.xfacthd.framedblocks.client.model.geometry.rect.*;
import io.github.xfacthd.framedblocks.client.model.geometry.slab.*;
import io.github.xfacthd.framedblocks.client.model.geometry.slope.*;
import io.github.xfacthd.framedblocks.client.model.geometry.slopeedge.*;
import io.github.xfacthd.framedblocks.client.model.geometry.slopepanel.*;
import io.github.xfacthd.framedblocks.client.model.geometry.slopepanelcorner.*;
import io.github.xfacthd.framedblocks.client.model.geometry.slopeslab.*;
import io.github.xfacthd.framedblocks.client.model.geometry.stairs.*;
import io.github.xfacthd.framedblocks.client.model.geometry.torch.*;
import io.github.xfacthd.framedblocks.client.model.item.BlockItemModelProviders;
import io.github.xfacthd.framedblocks.client.model.item.modelprovider.FenceBlockItemModelProvider;
import io.github.xfacthd.framedblocks.client.model.item.FramedBlockItemModel;
import io.github.xfacthd.framedblocks.client.model.item.TankItemModel;
import io.github.xfacthd.framedblocks.client.model.item.property.BlueprintProperty;
import io.github.xfacthd.framedblocks.client.model.special.FramedBannerFlagModel;
import io.github.xfacthd.framedblocks.client.model.special.FramedChestLidModel;
import io.github.xfacthd.framedblocks.client.model.wrapping.ModelWrappingManager;
import io.github.xfacthd.framedblocks.client.net.ClientNetworkHandler;
import io.github.xfacthd.framedblocks.client.render.block.FramedBannerRenderer;
import io.github.xfacthd.framedblocks.client.render.block.FramedChestRenderer;
import io.github.xfacthd.framedblocks.client.render.block.FramedHangingSignRenderer;
import io.github.xfacthd.framedblocks.client.render.block.FramedItemFrameRenderer;
import io.github.xfacthd.framedblocks.client.render.block.FramedSignRenderer;
import io.github.xfacthd.framedblocks.client.render.block.FramedTankRenderer;
import io.github.xfacthd.framedblocks.client.render.debug.FramedBlockDebugRenderer;
import io.github.xfacthd.framedblocks.client.render.debug.impl.CollapsibleBlockDebugRenderer;
import io.github.xfacthd.framedblocks.client.render.debug.impl.ConnectionPredicateDebugRenderer;
import io.github.xfacthd.framedblocks.client.render.debug.impl.DoubleBlockPartDebugRenderer;
import io.github.xfacthd.framedblocks.client.render.debug.impl.QuadWindingDebugRenderer;
import io.github.xfacthd.framedblocks.client.render.item.BannerItemRenderer;
import io.github.xfacthd.framedblocks.client.render.particle.BlockOverlayParticle;
import io.github.xfacthd.framedblocks.client.render.particle.FluidSpriteParticle;
import io.github.xfacthd.framedblocks.client.render.special.BlockOutlineRenderer;
import io.github.xfacthd.framedblocks.client.render.special.CollapsibleBlockIndicatorRenderer;
import io.github.xfacthd.framedblocks.client.render.special.GhostBlockRenderer;
import io.github.xfacthd.framedblocks.client.render.util.AnimationSplitterSource;
import io.github.xfacthd.framedblocks.client.render.util.AreaMaskSource;
import io.github.xfacthd.framedblocks.client.screen.FramedStorageScreen;
import io.github.xfacthd.framedblocks.client.screen.FramingSawScreen;
import io.github.xfacthd.framedblocks.client.screen.PoweredFramingSawScreen;
import io.github.xfacthd.framedblocks.client.screen.overlay.BlockInteractOverlayLayer;
import io.github.xfacthd.framedblocks.client.screen.overlay.impl.*;
import io.github.xfacthd.framedblocks.client.screen.pip.BlockPictureInPictureRenderer;
import io.github.xfacthd.framedblocks.client.screen.pip.SpinningItemPictureInPictureRenderer;
import io.github.xfacthd.framedblocks.client.screen.widget.BlockPreviewTooltipComponent;
import io.github.xfacthd.framedblocks.client.util.CacheCleaner;
import io.github.xfacthd.framedblocks.client.util.ClientEventHandler;
import io.github.xfacthd.framedblocks.client.util.ClientTaskQueue;
import io.github.xfacthd.framedblocks.client.util.KeyMappings;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.block.cube.FramedMiniCubeBlock;
import io.github.xfacthd.framedblocks.common.block.cube.FramedOneWayWindowBlock;
import io.github.xfacthd.framedblocks.common.block.cube.FramedTargetBlock;
import io.github.xfacthd.framedblocks.common.block.door.FramedDoorBlock;
import io.github.xfacthd.framedblocks.common.block.door.FramedFenceGateBlock;
import io.github.xfacthd.framedblocks.common.block.interactive.FramedFlowerPotBlock;
import io.github.xfacthd.framedblocks.common.block.interactive.FramedItemFrameBlock;
import io.github.xfacthd.framedblocks.common.block.interactive.button.FramedButtonBlock;
import io.github.xfacthd.framedblocks.common.block.interactive.button.FramedLargeButtonBlock;
import io.github.xfacthd.framedblocks.common.block.interactive.pressureplate.FramedWeightedPressurePlateBlock;
import io.github.xfacthd.framedblocks.common.block.sign.FramedStandingSignBlock;
import io.github.xfacthd.framedblocks.common.block.stairs.standard.FramedStairsBlock;
import io.github.xfacthd.framedblocks.common.data.BlockType;
import io.github.xfacthd.framedblocks.platform.client.ClientBlockEffects;
import io.github.xfacthd.framedblocks.platform.client.ClientEffectsSetup;
import io.github.xfacthd.framedblocks.platform.client.RenderingSetup;
import io.github.xfacthd.framedblocks.platform.client.event.ExtractBlockOutlineRenderStateEvent;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import io.github.xfacthd.framedblocks.platform.model.ModelEvent;
import io.github.xfacthd.framedblocks.platform.net.NetworkSetup;
import io.github.xfacthd.framedblocks.platform.net.RegisterClientPayloadHandlersEvent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltInBlockModelsCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.SpriteSourceRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.util.Set;
import java.util.function.Function;

public final class FBClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        // Own add-on events, dispatched through ModEvents
        ModEvents.addListener(AttachDebugRenderersEvent.class, FBClient::onAttachDebugRenderers);
        ModEvents.addListener(RegisterBlockItemModelProvidersEvent.class, FBClient::onRegisterBlockItemModelProviders);
        ModEvents.addListener(RegisterBlockInteractOverlaysEvent.class, FBClient::onRegisterBlockInteractOverlays);
        ModEvents.addListener(RegisterModelWrappersEvent.class, FBClient::onRegisterModelWrappers);
        ModEvents.addListener(RegisterOutlineRenderersEvent.class, BlockOutlineRenderers::onRegisterOutlineRenderers);
        ModEvents.addListener(RegisterGhostRenderBehavioursEvent.class, GhostRenderBehaviours::onRegisterGhostRenderBehaviours);
        ModEvents.addListener(ModelEvent.RegisterStandalone.class, FBClient::onRegisterStandaloneModels);
        ModEvents.addListener(ModelEvent.RegisterStandalone.class, ModelWrappingManager::onRegisterStandaloneModels);
        ModEvents.addListener(ModelEvent.BakingCompleted.class, FBClient::onModelsLoaded);
        ModEvents.addListener(RegisterClientPayloadHandlersEvent.class, ClientNetworkHandler::onRegisterPayloadHandlers);
        // Posted by WorldRenderBridge (RenderingSetup#initWorldRendering). The indicator has to run after the outline renderer, also if the event was cancelled
        ModEvents.addListener(ExtractBlockOutlineRenderStateEvent.class, BlockOutlineRenderer::onRenderBlockHighlight);
        ModEvents.addListener(ExtractBlockOutlineRenderStateEvent.class, CollapsibleBlockIndicatorRenderer::onRenderBlockHighlight);

        // Item model types, tint sources and special renderers are registered by RenderingSetup#initItemModels() (N-B2)
        registerMenuScreens();
        registerBlockEntityRenderers();
        registerBlockColors();
        registerParticleProviders();
        registerSpriteSources();
        registerTooltipComponents();
        registerPictureInPictureRenderers();
        registerClientEffects();
        KeyMappings.register();
        BlockInteractOverlayLayer.register();
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(RuntimeMaterialBaker.LISTENER_ID, (PreparableReloadListener) RuntimeMaterialBaker::reload);
        BuiltInBlockModelsCallback.EVENT.register(ModelWrappingManager::onRegisterBlockModels);

        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientTaskQueue.onClientTick());
        ClientTickEvents.START_CLIENT_TICK.register(client -> KeyMappings.onClientTick());
        // The connection is also torn down from the network thread (channelInactive), the caches are cleared on the client thread
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(ClientEventHandler::onClientDisconnect));

        ConfigScreenFactoryRegistry.INSTANCE.register(FramedConstants.MOD_ID, (modId, parent) -> new ConfigurationScreen(modId, parent));

        NetworkSetup.initClient();
        RenderingSetup.init();
        ClientEffectsSetup.init();
        onInitClientRegistries();
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.core.WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> menuScreens()
    {
        return (net.minecraft.core.WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) net.minecraft.client.core.registries.BuiltInClientRegistries.MENU_SCREEN;
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.core.WritableRegistry<net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<?, ?>> beRenderers()
    {
        return (net.minecraft.core.WritableRegistry<net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<?, ?>>) net.minecraft.client.core.registries.BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
    }

    private static void registerMenuScreens()
    {
        MenuScreens.register(menuScreens(), FBContent.MENU_TYPE_FRAMED_STORAGE.value(), FramedStorageScreen::new);
        MenuScreens.register(menuScreens(), FBContent.MENU_TYPE_FRAMED_DOUBLE_CHEST.value(), FramedStorageScreen::new);
        MenuScreens.register(menuScreens(), FBContent.MENU_TYPE_FRAMING_SAW.value(), FramingSawScreen::create);
        MenuScreens.register(menuScreens(), FBContent.MENU_TYPE_POWERED_FRAMING_SAW.value(), PoweredFramingSawScreen::new);
    }

    private static void registerBlockEntityRenderers()
    {
        BlockEntityRenderers.register(beRenderers(), FBContent.BE_TYPE_FRAMED_SIGN.value(), FramedSignRenderer::new);
        BlockEntityRenderers.register(beRenderers(), FBContent.BE_TYPE_FRAMED_HANGING_SIGN.value(), FramedHangingSignRenderer::new);
        BlockEntityRenderers.register(beRenderers(), FBContent.BE_TYPE_FRAMED_CHEST.value(), FramedChestRenderer::new);
        BlockEntityRenderers.register(beRenderers(), FBContent.BE_TYPE_FRAMED_ITEM_FRAME.value(), FramedItemFrameRenderer::new);
        BlockEntityRenderers.register(beRenderers(), FBContent.BE_TYPE_FRAMED_TANK.value(), FramedTankRenderer::new);
        BlockEntityRenderers.register(beRenderers(), FBContent.BE_TYPE_FRAMED_BANNER.value(), FramedBannerRenderer::new);
    }

    private static void registerBlockColors()
    {
        Block[] blocks = FBContent.getRegisteredBlocks()
                .stream()
                .map(Holder::value)
                .filter(IFramedBlock.class::isInstance)
                .toArray(Block[]::new);

        BlockColorRegistry.register(ClientBlockEffects.TINTS_FACTORY, blocks);
    }

    private static void registerParticleProviders()
    {
        ParticleProviderRegistry.getInstance().register(FBContent.FLUID_PARTICLE.get(), new FluidSpriteParticle.Provider());
        ParticleProviderRegistry.getInstance().register(FBContent.BLOCK_OVERLAY_PARTICLE.value(), new BlockOverlayParticle.Provider());
    }

    private static void registerSpriteSources()
    {
        SpriteSourceRegistry.register(Utils.id("anim_splitter"), AnimationSplitterSource.CODEC);
        SpriteSourceRegistry.register(Utils.id("area_mask"), AreaMaskSource.CODEC);
    }

    private static void registerTooltipComponents()
    {
        ClientTooltipComponentCallback.EVENT.register(data -> data instanceof BlockPreviewTooltipComponent component ? component : null);
    }

    private static void registerPictureInPictureRenderers()
    {
        PictureInPictureRendererRegistry.register(ctx -> new SpinningItemPictureInPictureRenderer());
        PictureInPictureRendererRegistry.register(ctx -> new BlockPictureInPictureRenderer());
    }

    private static void registerClientEffects()
    {
        FBContent.getRegisteredBlocks()
                .stream()
                .map(Holder::value)
                .filter(IFramedBlock.class::isInstance)
                .forEach(block -> ClientBlockEffects.register(switch (block)
                {
                    case FramedItemFrameBlock _ -> NoEffectsClientBlockExtensions.INSTANCE;
                    case FramedOneWayWindowBlock _ -> new OneWayWindowClientBlockExtensions();
                    case FramedTargetBlock _ -> new TargetClientBlockExtensions();
                    case FramedFlowerPotBlock _ -> new FlowerPotClientBlockExtensions();
                    case IFramedDoubleBlock _ -> FramedClientDoubleBlockExtensions.INSTANCE;
                    default -> FramedClientBlockExtensions.INSTANCE;
                }, block));
    }

    private static void onAttachDebugRenderers(AttachDebugRenderersEvent event)
    {
        FBContent.getBlockEntities().forEach(type -> event.attach(type.value(), ConnectionPredicateDebugRenderer.INSTANCE));
        FBContent.getBlockEntities().forEach(type -> event.attach(type.value(), QuadWindingDebugRenderer.INSTANCE));
        FBContent.getDoubleBlockEntities().forEach(type -> event.attach(type.value(), DoubleBlockPartDebugRenderer.INSTANCE));

        event.attach(FBContent.BE_TYPE_FRAMED_COLLAPSIBLE_BLOCK.value(), CollapsibleBlockDebugRenderer.INSTANCE);
    }

    private static void onRegisterBlockItemModelProviders(RegisterBlockItemModelProvidersEvent event)
    {
        event.register(Utils.id("default"), BlockItemModelProvider.DEFAULT);
        event.register(Utils.id("fence"), FenceBlockItemModelProvider.INSTANCE);
    }


    private static void onRegisterBlockInteractOverlays(RegisterBlockInteractOverlaysEvent event)
    {
        event.register("state_lock", new StateLockOverlay());
        event.register("toggle_waterloggable", new ToggleWaterloggableOverlay());
        event.register("toggle_alt_slope", new ToggleAltSlopeOverlay());
        event.register("reinforcement", new ReinforcementOverlay());
        event.register("prism_offset", new PrismOffsetOverlay());
        event.register("split_line", new SplitLineOverlay());
        event.register("one_way_window", new OneWayWindowOverlay());
        event.register("frame_background", new FrameBackgroundOverlay());
        event.register("camo_rotation", new CamoRotationOverlay());
        event.register("trapdoor_texture_rotation", new TrapdoorTextureRotationOverlay());
        event.register("copycat_style", new CopycatStyleOverlay());
    }

    private static void onRegisterModelWrappers(RegisterModelWrappersEvent event)
    {
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CUBE, FramedCubeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLOPE, FramedSlopeGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_SLOPE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_HALF_SLOPE, FramedHalfSlopeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_VERTICAL_HALF_SLOPE, FramedVerticalHalfSlopeGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DIVIDED_SLOPE, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_HALF_SLOPE, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_VERTICAL_DOUBLE_HALF_SLOPE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CORNER_SLOPE, FramedCornerSlopeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_INNER_CORNER_SLOPE, FramedInnerCornerSlopeGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_CORNER, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PRISM_CORNER, FramedPrismCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_INNER_PRISM_CORNER, FramedInnerPrismCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_PRISM_CORNER, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_THREEWAY_CORNER, FramedThreewayCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_INNER_THREEWAY_CORNER, FramedInnerThreewayCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_THREEWAY_CORNER, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLOPE_EDGE, FramedSlopeEdgeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CROWN_MOLDING, FramedCrownMoldingGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_INNER_CROWN_MOLDING_CORNER, FramedCrownMoldingCornerGeometry::inner, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_OUTER_CROWN_MOLDING_CORNER, FramedCrownMoldingCornerGeometry::outer, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ELEVATED_SLOPE_EDGE, FramedElevatedSlopeEdgeGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ELEVATED_DOUBLE_SLOPE_EDGE, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_SLOPE_EDGE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CORNER_SLOPE_EDGE, FramedCornerSlopeEdgeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_INNER_CORNER_SLOPE_EDGE, FramedInnerCornerSlopeEdgeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ELEVATED_CORNER_SLOPE_EDGE, FramedElevatedCornerSlopeEdgeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ELEVATED_INNER_CORNER_SLOPE_EDGE, FramedElevatedInnerCornerSlopeEdgeGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ELEVATED_DOUBLE_CORNER_SLOPE_EDGE, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ELEVATED_DOUBLE_INNER_CORNER_SLOPE_EDGE, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_CORNER_SLOPE_EDGE, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_INNER_CORNER_SLOPE_EDGE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_THREEWAY_CORNER_SLOPE_EDGE, FramedThreewayCornerSlopeEdgeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_INNER_THREEWAY_CORNER_SLOPE_EDGE, FramedInnerThreewayCornerSlopeEdgeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLOPE_EDGE_SLAB, FramedSlopeEdgeSlabGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLOPE_EDGE_PANEL, FramedSlopeEdgePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ARCH, FramedArchGeometry::arch, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_INNER_ARCH, FramedArchGeometry::innerArch, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLAB, FramedSlabGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_SLAB, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ADJ_DOUBLE_SLAB, AdjustableDoubleBlockItemModelInfo.STANDARD, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ADJ_DOUBLE_COPYCAT_SLAB, AdjustableDoubleBlockItemModelInfo.COPYCAT, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DIVIDED_SLAB, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLAB_EDGE, FramedSlabEdgeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLAB_CORNER, FramedSlabCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PANEL, FramedPanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ADJ_DOUBLE_PANEL, AdjustableDoubleBlockItemModelInfo.STANDARD, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ADJ_DOUBLE_COPYCAT_PANEL, AdjustableDoubleBlockItemModelInfo.COPYCAT, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DIVIDED_PANEL_HOR, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DIVIDED_PANEL_VERT, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CORNER_PILLAR, FramedCornerPillarGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_STAIRS, FramedStairsGeometry::new, FramedStairsBlock.STATE_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_STAIRS, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_HALF_STAIRS, FramedHalfStairsGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DIVIDED_STAIRS, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_HALF_STAIRS, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_SLICED_STAIRS_SLAB, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_SLICED_STAIRS_PANEL, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLOPED_STAIRS, FramedSlopedStairsGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_SLOPED_DOUBLE_STAIRS, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_SLICED_SLOPED_STAIRS_SLAB, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_SLICED_SLOPED_STAIRS_SLOPE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_VERTICAL_STAIRS, FramedVerticalStairsGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_VERTICAL_DOUBLE_STAIRS, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_VERTICAL_HALF_STAIRS, FramedVerticalHalfStairsGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_VERTICAL_DIVIDED_STAIRS, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_VERTICAL_DOUBLE_HALF_STAIRS, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_VERTICAL_SLICED_STAIRS, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_VERTICAL_SLOPED_STAIRS, FramedVerticalSlopedStairsGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_VERTICAL_SLOPED_DOUBLE_STAIRS, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_VERTICAL_SLICED_SLOPED_STAIRS_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_VERTICAL_SLICED_SLOPED_STAIRS_SLOPE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_THREEWAY_CORNER_PILLAR, FramedThreewayCornerPillarGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_THREEWAY_CORNER_PILLAR, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_WALL, FramedWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FENCE, FramedFenceGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FENCE_GATE, FramedFenceGateGeometry::new, FramedFenceGateBlock.FenceGateStateMerger.INSTANCE);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_DOOR, FramedDoorGeometry::wood, FramedDoorBlock.DoorStateMerger.INSTANCE);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_IRON_DOOR, FramedDoorGeometry::iron, FramedDoorBlock.DoorStateMerger.INSTANCE);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_TRAP_DOOR, FramedTrapDoorGeometry::wood, WrapHelper.POWERED_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_IRON_TRAP_DOOR, FramedTrapDoorGeometry::iron, WrapHelper.POWERED_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PRESSURE_PLATE, FramedPressurePlateGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.copy(FBContent.BLOCK_FRAMED_WATERLOGGABLE_PRESSURE_PLATE, FBContent.BLOCK_FRAMED_PRESSURE_PLATE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_STONE_PRESSURE_PLATE, FramedMarkedPressurePlateGeometry::stone, WrapHelper.DEFAULT_MERGER);
        WrapHelper.copy(FBContent.BLOCK_FRAMED_WATERLOGGABLE_STONE_PRESSURE_PLATE, FBContent.BLOCK_FRAMED_STONE_PRESSURE_PLATE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_OBSIDIAN_PRESSURE_PLATE, FramedMarkedPressurePlateGeometry::obsidian, WrapHelper.DEFAULT_MERGER);
        WrapHelper.copy(FBContent.BLOCK_FRAMED_WATERLOGGABLE_OBSIDIAN_PRESSURE_PLATE, FBContent.BLOCK_FRAMED_OBSIDIAN_PRESSURE_PLATE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_GOLD_PRESSURE_PLATE, FramedMarkedPressurePlateGeometry::gold, FramedWeightedPressurePlateBlock.STATE_MERGER);
        WrapHelper.copy(FBContent.BLOCK_FRAMED_WATERLOGGABLE_GOLD_PRESSURE_PLATE, FBContent.BLOCK_FRAMED_GOLD_PRESSURE_PLATE, FramedWeightedPressurePlateBlock.STATE_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_IRON_PRESSURE_PLATE, FramedMarkedPressurePlateGeometry::iron, FramedWeightedPressurePlateBlock.STATE_MERGER);
        WrapHelper.copy(FBContent.BLOCK_FRAMED_WATERLOGGABLE_IRON_PRESSURE_PLATE, FBContent.BLOCK_FRAMED_IRON_PRESSURE_PLATE, FramedWeightedPressurePlateBlock.STATE_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LADDER, FramedLadderGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_BUTTON, FramedButtonGeometry::new, FramedButtonBlock.STATE_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_STONE_BUTTON, FramedStoneButtonGeometry::create, FramedButtonBlock.STATE_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_BUTTON, FramedLargeButtonGeometry::new, FramedLargeButtonBlock.LARGE_STATE_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_STONE_BUTTON, FramedLargeStoneButtonGeometry::create, FramedLargeButtonBlock.LARGE_STATE_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LEVER, FramedLeverGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SIGN, FramedSignGeometry::new, FramedStandingSignBlock.RotatingSignStateMerger.INSTANCE);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_WALL_SIGN, FramedWallSignGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_HANGING_SIGN, FramedCeilingHangingSignGeometry::new, FramedStandingSignBlock.RotatingSignStateMerger.INSTANCE);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_WALL_HANGING_SIGN, FramedWallHangingSignGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_TORCH, FramedTorchGeometry::normal, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_WALL_TORCH, FramedWallTorchGeometry::normal, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SOUL_TORCH, FramedTorchGeometry::soul, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SOUL_WALL_TORCH, FramedWallTorchGeometry::soul, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_COPPER_TORCH, FramedTorchGeometry::copper, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_COPPER_WALL_TORCH, FramedWallTorchGeometry::copper, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_REDSTONE_TORCH, FramedTorchGeometry::redstone, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_REDSTONE_WALL_TORCH, FramedWallTorchGeometry::redstone, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_BOARD, FramedBoardGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLOOR_BOARD, FramedFloorBoardGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_WALL_BOARD, FramedWallBoardGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_GLOWING_CUBE, FramedGlowingCubeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_HALF_BOARD, FramedHalfBoardGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DIVIDED_BOARD, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CORNER_BOARD, FramedCornerBoardGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_INNER_CORNER_BOARD, FramedInnerCornerBoardGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_CORNER_BOARD, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_WALL_SHELF, FramedRectGeometry::wallShelf, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CORNER_STRIP, FramedCornerStripGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LATTICE, FramedLatticeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_THICK_LATTICE, FramedLatticeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CHEST, FramedChestGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SECRET_STORAGE, FramedCubeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_BARREL, FramedBarrelGeometry::new, Utils.concat(Set.of(BlockStateProperties.OPEN), WrapHelper.IGNORED_PROPS));
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CRAFTING_TABLE, FramedCubeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_TANK, FramedCubeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_BARS, FramedBarsGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PANE, FramedPaneGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_HORIZONTAL_PANE, FramedHorizontalPaneGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_WINDOW_FRAME, FramedRectGeometry::windowFrame, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_RAIL_SLOPE, FramedRailSlopeGeometry::normal, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_POWERED_RAIL_SLOPE, FramedRailSlopeGeometry::powered, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_DETECTOR_RAIL_SLOPE, FramedRailSlopeGeometry::detector, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ACTIVATOR_RAIL_SLOPE, FramedRailSlopeGeometry::activator, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FANCY_RAIL, FramedFancyRailGeometry::normal, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FANCY_POWERED_RAIL, FramedFancyRailGeometry::powered, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FANCY_DETECTOR_RAIL, FramedFancyRailGeometry::detector, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FANCY_ACTIVATOR_RAIL, FramedFancyRailGeometry::activator, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FANCY_RAIL_SLOPE, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FANCY_POWERED_RAIL_SLOPE, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FANCY_DETECTOR_RAIL_SLOPE, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FANCY_ACTIVATOR_RAIL_SLOPE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLOWER_POT, FramedFlowerPotGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_TABLE, FramedRectGeometry::table, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CHAIR, FramedRectGeometry::chair, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_STOOL, FramedRectGeometry::stool, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PILLAR, FramedPillarGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_HALF_PILLAR, FramedHalfPillarGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PILLAR_SOCKET, FramedPillarSocketGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_SPLIT_PILLAR_SOCKET, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_POST, FramedPillarGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_OCTAGONAL_PILLAR, FramedOctagonalPillarGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_DIAGONAL_BRACE, FramedDiagonalBraceGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CORBEL, FramedRectGeometry::corbel, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_COLLAPSIBLE_BLOCK, FramedCollapsibleBlockGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_COLLAPSIBLE_COPYCAT_BLOCK, FramedCollapsibleCopycatBlockGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_BOUNCY_CUBE, FramedMarkedCubeGeometry::slime, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_REDSTONE_BLOCK, FramedMarkedCubeGeometry::redstone, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_REDSTONE_LAMP, FramedCubeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PRISM, FramedPrismGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ELEVATED_INNER_PRISM, FramedElevatedInnerPrismGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ELEVATED_INNER_DOUBLE_PRISM, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLOPED_PRISM, FramedSlopedPrismGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ELEVATED_INNER_SLOPED_PRISM, FramedElevatedInnerSlopedPrismGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ELEVATED_INNER_DOUBLE_SLOPED_PRISM, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLOPE_SLAB, FramedSlopeSlabGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ELEVATED_SLOPE_SLAB, FramedElevatedSlopeSlabGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_COMPOUND_SLOPE_SLAB, FramedCompoundSlopeSlabGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_SLOPE_SLAB, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_INVERSE_DOUBLE_SLOPE_SLAB, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_ELEVATED_DOUBLE_SLOPE_SLAB, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_SLOPE_SLAB, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLAT_SLOPE_SLAB_CORNER, FramedFlatSlopeSlabCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLAT_INNER_SLOPE_SLAB_CORNER, FramedFlatInnerSlopeSlabCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLAT_ELEVATED_SLOPE_SLAB_CORNER, FramedFlatElevatedSlopeSlabCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLAT_ELEVATED_INNER_SLOPE_SLAB_CORNER, FramedFlatElevatedInnerSlopeSlabCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_DOUBLE_SLOPE_SLAB_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_INVERSE_DOUBLE_SLOPE_SLAB_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_ELEVATED_DOUBLE_SLOPE_SLAB_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_ELEVATED_INNER_DOUBLE_SLOPE_SLAB_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_STACKED_SLOPE_SLAB_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_STACKED_INNER_SLOPE_SLAB_CORNER, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SLOPE_PANEL, FramedSlopePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_EXTENDED_SLOPE_PANEL, FramedExtendedSlopePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_COMPOUND_SLOPE_PANEL, FramedCompoundSlopePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_DOUBLE_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_INVERSE_DOUBLE_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_EXTENDED_DOUBLE_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLAT_SLOPE_PANEL_CORNER, FramedFlatSlopePanelCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLAT_INNER_SLOPE_PANEL_CORNER, FramedFlatInnerSlopePanelCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLAT_EXTENDED_SLOPE_PANEL_CORNER, FramedFlatExtendedSlopePanelCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_FLAT_EXTENDED_INNER_SLOPE_PANEL_CORNER, FramedFlatExtendedInnerSlopePanelCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_DOUBLE_SLOPE_PANEL_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_INVERSE_DOUBLE_SLOPE_PANEL_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_EXTENDED_DOUBLE_SLOPE_PANEL_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_EXTENDED_INNER_DOUBLE_SLOPE_PANEL_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_STACKED_SLOPE_PANEL_CORNER, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_FLAT_STACKED_INNER_SLOPE_PANEL_CORNER, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SMALL_CORNER_SLOPE_PANEL, FramedSmallCornerSlopePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SMALL_CORNER_SLOPE_PANEL_WALL, FramedSmallCornerSlopePanelWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_CORNER_SLOPE_PANEL, FramedLargeCornerSlopePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_CORNER_SLOPE_PANEL_WALL, FramedLargeCornerSlopePanelWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SMALL_INNER_CORNER_SLOPE_PANEL, FramedSmallInnerCornerSlopePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SMALL_INNER_CORNER_SLOPE_PANEL_WALL, FramedSmallInnerCornerSlopePanelWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_INNER_CORNER_SLOPE_PANEL, FramedLargeInnerCornerSlopePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_INNER_CORNER_SLOPE_PANEL_WALL, FramedLargeInnerCornerSlopePanelWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_EXTENDED_CORNER_SLOPE_PANEL, FramedExtendedCornerSlopePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_EXTENDED_CORNER_SLOPE_PANEL_WALL, FramedExtendedCornerSlopePanelWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_EXTENDED_INNER_CORNER_SLOPE_PANEL, FramedExtendedInnerCornerSlopePanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_EXTENDED_INNER_CORNER_SLOPE_PANEL_WALL, FramedExtendedInnerCornerSlopePanelWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_SMALL_DOUBLE_CORNER_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_SMALL_DOUBLE_CORNER_SLOPE_PANEL_WALL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_LARGE_DOUBLE_CORNER_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_LARGE_DOUBLE_CORNER_SLOPE_PANEL_WALL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_INVERSE_DOUBLE_CORNER_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_INVERSE_DOUBLE_CORNER_SLOPE_PANEL_WALL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_EXTENDED_DOUBLE_CORNER_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_EXTENDED_DOUBLE_CORNER_SLOPE_PANEL_WALL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_EXTENDED_INNER_DOUBLE_CORNER_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_EXTENDED_INNER_DOUBLE_CORNER_SLOPE_PANEL_WALL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_CORNER_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_CORNER_SLOPE_PANEL_WALL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_INNER_CORNER_SLOPE_PANEL, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_INNER_CORNER_SLOPE_PANEL_WALL, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SMALL_PRISM_SLOPE_PANEL_CORNER, FramedSmallPrismSlopePanelCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SMALL_PRISM_SLOPE_PANEL_CORNER_WALL, FramedSmallPrismSlopePanelCornerWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_PRISM_SLOPE_PANEL_CORNER, FramedLargePrismSlopePanelCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_PRISM_SLOPE_PANEL_CORNER_WALL, FramedLargePrismSlopePanelCornerWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SMALL_INNER_PRISM_SLOPE_PANEL_CORNER, FramedSmallInnerPrismSlopePanelCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SMALL_INNER_PRISM_SLOPE_PANEL_CORNER_WALL, FramedSmallInnerPrismSlopePanelCornerWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_INNER_PRISM_SLOPE_PANEL_CORNER, FramedLargeInnerPrismSlopePanelCornerGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LARGE_INNER_PRISM_SLOPE_PANEL_CORNER_WALL, FramedLargeInnerPrismSlopePanelCornerWallGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PYRAMID, FramedPyramidGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PYRAMID_SLAB, FramedPyramidSlabGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ELEVATED_PYRAMID_SLAB, FramedElevatedPyramidSlabGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_UPPER_PYRAMID_SLAB, FramedUpperPyramidSlabGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_STACKED_PYRAMID_SLAB, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_TARGET, FramedTargetGeometry::new, StateMerger.IGNORE_ALL);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_GATE, FramedDoorGeometry::wood, FramedDoorBlock.DoorStateMerger.INSTANCE);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_IRON_GATE, FramedDoorGeometry::iron, FramedDoorBlock.DoorStateMerger.INSTANCE);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ITEM_FRAME, FramedItemFrameGeometry::normal, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_GLOWING_ITEM_FRAME, FramedItemFrameGeometry::glowing, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_MINI_CUBE, FramedMiniCubeGeometry::new, FramedMiniCubeBlock.MiniCubeStateMerger.INSTANCE);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_ONE_WAY_WINDOW, FramedOneWayWindowGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_BOOKSHELF, FramedBookshelfGeometry::normal, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CHISELED_BOOKSHELF, FramedBookshelfGeometry::chiseled, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CENTERED_SLAB, FramedCenteredSlabGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CENTERED_PANEL, FramedCenteredPanelGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_MASONRY_CORNER_SEGMENT, FramedMasonryCornerSegmentGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_MASONRY_CORNER, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CHECKERED_CUBE_SEGMENT, FramedCheckeredCubeSegmentGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_CHECKERED_CUBE, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CHECKERED_SLAB_SEGMENT, FramedCheckeredSlabSegmentGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_CHECKERED_SLAB, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CHECKERED_PANEL_SEGMENT, FramedCheckeredPanelSegmentGeometry::new, WrapHelper.DEFAULT_MERGER);
        wrapDoubleModel(FBContent.BLOCK_FRAMED_CHECKERED_PANEL, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_TUBE, FramedTubeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CORNER_TUBE, FramedCornerTubeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_CHAIN, FramedChainGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LANTERN, FramedLanternGeometry::normal, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_SOUL_LANTERN, FramedLanternGeometry::soul, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_COPPER_LANTERN, FramedLanternGeometry::copper, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_HOPPER, FramedHopperGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LAYERED_CUBE, FramedLayeredCubeGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_LIGHTNING_ROD, FramedLightningRodGeometry::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrap(FBContent.BLOCK_FRAMED_PATH, FramedPathGeometry::new, WrapHelper.DEFAULT_MERGER);

        WrapHelper.wrapEmpty(FBContent.BLOCK_FRAMED_BANNER);
        WrapHelper.wrapEmpty(FBContent.BLOCK_FRAMED_WALL_BANNER);

        WrapHelper.wrapStandalone(FramedChestRenderer.WRAPPER_KEY, FramedChestLidGeometry::new, FramedChestLidModel::new, WrapHelper.DEFAULT_MERGER);
        WrapHelper.wrapStandalone(FramedBannerRenderer.WRAPPER_KEY, FramedBannerFlagGeometry::new, FramedBannerFlagModel::new, FramedBannerFlagGeometry.STATE_MERGER);

        WrapHelper.overrideBlockModelFactory(FBContent.BLOCK_FRAMED_BANNER, BannerItemRenderer::createBlockModel);
        WrapHelper.overrideBlockModelFactory(FBContent.BLOCK_FRAMED_WALL_BANNER, BannerItemRenderer::createBlockModel);
    }

    private static void onRegisterStandaloneModels(ModelEvent.RegisterStandalone event)
    {
        ModelUtils.registerStandaloneForLoading(event, FluidCubeModel.BARE_MODEL);
        ModelUtils.registerStandaloneForLoading(event, FluidCubeModel.BARE_MODEL_SINGLE);
    }

    private static void onModelsLoaded(ModelEvent.BakingCompleted event)
    {
        CacheCleaner.clearExternalGeometryCaches(CacheCleaner.Reason.RELOAD);
        FramedBlockStateModel.collectCubeBaseModels(event.getBakingResult().blockStateModels());

        ModelWrappingManager.printWrappingInfo(event.getBakingResult().blockStateModels());
    }

    /**
     * Replaces NeoForge's {@code InitializeClientRegistriesEvent}, which fired before the first resource reload.
     * <p>
     * Fabric invokes the client entrypoints from the constructor of {@code Minecraft} (fabric-loader's entrypoint patch
     * injects right after the game directory was set), i.e. before the {@code Options}, the {@code GameRenderer}, the
     * resource manager and thus before the first resource reload exists. Running this at the end of
     * {@link #onInitializeClient()} is therefore early enough, also for the model wrapper registration which has to
     * precede model loading. {@code fireRegistration()} additionally is the first thing the model loading does
     * ({@code FramedModelLoadingPlugin#ensureWrappersRegistered()}) and stays idempotent.
     * <p>
     * The order is relevant: the wrapper registration has to precede {@code BlockOutlineRenderer.init()}, which builds
     * outline renderers reading the state mergers of the registered wrappers
     */
    private static void onInitClientRegistries()
    {
        ModelWrappingManager.fireRegistration();
        FramedBlockDebugRenderer.init();
        BlockOutlineRenderer.init();
        GhostBlockRenderer.init();
        BlockItemModelProviders.init();
    }

    private static void wrapDoubleModel(Holder<Block> block, @SuppressWarnings("SameParameterValue") StateMerger stateMerger)
    {
        wrapDoubleModel(block, DoubleBlockItemModelInfo.INSTANCE, stateMerger);
    }

    private static void wrapDoubleModel(Holder<Block> block, ItemModelInfo itemModelInfo, StateMerger stateMerger)
    {
        WrapHelper.wrapDouble(block, itemModelInfo, stateMerger);
    }
}
