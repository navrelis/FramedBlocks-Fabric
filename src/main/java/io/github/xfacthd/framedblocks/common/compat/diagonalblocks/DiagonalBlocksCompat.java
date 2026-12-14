package io.github.xfacthd.framedblocks.common.compat.diagonalblocks;

import fuzs.diagonalblocks.common.api.v2.block.type.DiagonalBlockType;
import fuzs.diagonalblocks.common.api.v2.block.type.DiagonalBlockTypes;
import io.github.xfacthd.framedblocks.FramedBlocks;
import io.github.xfacthd.framedblocks.api.block.render.FramedClientBlockExtensions;
import io.github.xfacthd.framedblocks.api.model.wrapping.RegisterModelWrappersEvent;
import io.github.xfacthd.framedblocks.api.model.wrapping.WrapHelper;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.block.pane.FramedPaneBlock;
import io.github.xfacthd.framedblocks.common.block.pillar.FramedFenceBlock;
import io.github.xfacthd.framedblocks.common.data.BlockType;
import io.github.xfacthd.framedblocks.platform.Platform;
import io.github.xfacthd.framedblocks.platform.client.ClientBlockEffects;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * Verified against Diagonal Blocks 21.11.1 (core library, the block types are registered by Diagonal Fences/Windows)
 */
public final class DiagonalBlocksCompat
{
    private static boolean loaded = false;

    /**
     * Must run before any framed block is registered because Diagonal Blocks decides whether to create a diagonal
     * variant of a block at the time the block is added to the registry. Must not load {@code FBContent}
     */
    public static void initEarly()
    {
        if (Platform.isModLoaded("diagonalblocks"))
        {
            try
            {
                GuardedAccess.initEarly();
                loaded = true;
            }
            catch (Throwable t)
            {
                FramedBlocks.LOGGER.error("Failed to initialize Diagonal Blocks integration", t);
            }
        }
    }

    public static void init()
    {
        if (loaded && Platform.isClient())
        {
            try
            {
                GuardedClientAccess.init();
            }
            catch (Throwable t)
            {
                loaded = false;
                FramedBlocks.LOGGER.error("Failed to initialize Diagonal Blocks integration", t);
            }
        }
    }

    public static void commonSetup()
    {
        if (loaded)
        {
            try
            {
                GuardedAccess.commonSetup();
            }
            catch (Throwable t)
            {
                FramedBlocks.LOGGER.error("Failed to add Diagonal Blocks variants to the framed block entity type", t);
            }
        }
    }

    public static boolean isFramedFence(BlockState state)
    {
        return (loaded && GuardedAccess.isFramedFence(state)) || state.getBlock() instanceof FramedFenceBlock;
    }

    public static boolean isFramedPane(BlockState state)
    {
        return (loaded && GuardedAccess.isFramedPane(state)) || state.getBlock() instanceof FramedPaneBlock;
    }

    private static final class GuardedAccess
    {
        public static void initEarly()
        {
            // FBContent must not be touched here, its static initializer registers the blocks
            DiagonalBlockTypes.FENCE.registerBlockFactory(
                    Utils.id(BlockType.FRAMED_FENCE.getName()),
                    _ -> FramedDiagonalFenceBlock::new
            );
            DiagonalBlockTypes.WINDOW.registerBlockFactory(
                    Utils.id(BlockType.FRAMED_PANE.getName()),
                    _ -> FramedDiagonalGlassPaneBlock::new
            );
            DiagonalBlockTypes.WINDOW.disableBlockFactory(Utils.id(BlockType.FRAMED_BARS.getName()));
            DiagonalBlockTypes.WALL.disableBlockFactory(Utils.id(BlockType.FRAMED_WALL.getName()));
        }

        public static void commonSetup()
        {
            // Diagonal Blocks may register its blocks before or after this mod, so handle both already registered
            // and future entries. Replaces NeoForge's BlockEntityTypeAddBlocksEvent, the Fabric API
            // (fabric-object-builder-api-v1) makes BlockEntityType#validBlocks mutable and exposes it through
            // FabricBlockEntityType#addValidBlock(), so no access widener or mixin is needed
            RegistryEntryAddedCallback.allEntries(BuiltInRegistries.BLOCK, GuardedAccess::onBlockAdded);
        }

        private static void onBlockAdded(Holder.Reference<Block> holder)
        {
            Identifier id = holder.key().identifier();
            if (isDiagonalVariant(DiagonalBlockTypes.FENCE, FBContent.BLOCK_FRAMED_FENCE, id) ||
                isDiagonalVariant(DiagonalBlockTypes.WINDOW, FBContent.BLOCK_FRAMED_PANE, id))
            {
                FBContent.BE_TYPE_FRAMED_BLOCK.value().addValidBlock(holder.value());
            }
        }

        private static boolean isDiagonalVariant(DiagonalBlockType type, Holder<Block> srcBlock, Identifier id)
        {
            return id.equals(getBlockName(type, srcBlock));
        }

        public static boolean isFramedFence(BlockState state)
        {
            return state.getBlock() instanceof FramedDiagonalFenceBlock;
        }

        public static boolean isFramedPane(BlockState state)
        {
            return state.getBlock() instanceof FramedDiagonalGlassPaneBlock;
        }

        private static Identifier getBlockName(DiagonalBlockType type, Holder<Block> srcBlock)
        {
            Identifier srcName = Utils.getKeyOrThrow(srcBlock).identifier();
            return type.id(srcName.getNamespace() + "/" + srcName.getPath());
        }

        private static Optional<Holder.Reference<Block>> getBlock(DiagonalBlockType type, Holder<Block> srcBlock)
        {
            return BuiltInRegistries.BLOCK.get(ResourceKey.create(Registries.BLOCK, getBlockName(type, srcBlock)));
        }

        private GuardedAccess() { }
    }

    private static final class GuardedClientAccess
    {
        public static void init()
        {
            ModEvents.addListener(RegisterModelWrappersEvent.class, GuardedClientAccess::onRegisterModelWrappers);
            ClientLifecycleEvents.CLIENT_STARTED.register(_ -> registerBlockEffects());
        }

        private static void onRegisterModelWrappers(RegisterModelWrappersEvent event)
        {
            GuardedAccess.getBlock(DiagonalBlockTypes.FENCE, FBContent.BLOCK_FRAMED_FENCE).ifPresent(
                    holder -> WrapHelper.wrap(holder, FramedDiagonalFenceGeometry::new, WrapHelper.DEFAULT_MERGER)
            );
            GuardedAccess.getBlock(DiagonalBlockTypes.WINDOW, FBContent.BLOCK_FRAMED_PANE).ifPresent(
                    holder -> WrapHelper.wrap(holder, FramedDiagonalPaneGeometry::new, WrapHelper.DEFAULT_MERGER)
            );
        }

        private static void registerBlockEffects()
        {
            GuardedAccess.getBlock(DiagonalBlockTypes.FENCE, FBContent.BLOCK_FRAMED_FENCE).ifPresent(
                    holder ->
                    {
                        ClientBlockEffects.register(FramedClientBlockExtensions.INSTANCE, holder.value());
                        BlockColorRegistry.register(ClientBlockEffects.TINTS_FACTORY, holder.value());
                    }
            );
            GuardedAccess.getBlock(DiagonalBlockTypes.WINDOW, FBContent.BLOCK_FRAMED_PANE).ifPresent(
                    holder ->
                    {
                        ClientBlockEffects.register(FramedClientBlockExtensions.INSTANCE, holder.value());
                        BlockColorRegistry.register(ClientBlockEffects.TINTS_FACTORY, holder.value());
                    }
            );
        }
    }

    private DiagonalBlocksCompat() { }
}
