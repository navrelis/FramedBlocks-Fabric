package io.github.xfacthd.framedblocks.client.model.unbaked;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.xfacthd.framedblocks.api.model.standalone.StandaloneWrapperKey;
import io.github.xfacthd.framedblocks.client.model.wrapping.ModelWrappingHandler;
import io.github.xfacthd.framedblocks.client.model.wrapping.ModelWrappingManager;
import io.github.xfacthd.framedblocks.client.model.wrapping.StandaloneWrapperKeys;
import io.github.xfacthd.framedblocks.platform.model.CustomBlockModelDefinition;
import io.github.xfacthd.framedblocks.platform.model.CustomBlockModelDefinitions;
import io.github.xfacthd.framedblocks.platform.model.FramedModelLoadingPlugin;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import io.github.xfacthd.framedblocks.common.data.StateCacheBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public record FramedBlockModelDefinition(
        Either<BlockStateModelDispatcher, SingleVariant.Unbaked> baseModel,
        Map<String, SingleVariant.Unbaked> auxModels,
        Optional<StandaloneWrapperKey<?>> wrapperKey
) implements CustomBlockModelDefinition
{
    public static final MapCodec<FramedBlockModelDefinition> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            // Fabric: VANILLA_MAP_CODEC replaces NeoForge's BlockStateModelDispatcher.VANILLA_CODEC (variants/multipart inline)
            Codec.mapEither(CustomBlockModelDefinitions.VANILLA_MAP_CODEC, SingleVariant.Unbaked.MAP_CODEC.fieldOf("base_model"))
                    .forGetter(FramedBlockModelDefinition::baseModel),
            Codec.unboundedMap(Codec.STRING, SingleVariant.Unbaked.CODEC)
                    .optionalFieldOf("aux_models", Map.of())
                    .xmap(Map::copyOf, Function.identity())
                    .forGetter(FramedBlockModelDefinition::auxModels),
            StandaloneWrapperKeys.CODEC.optionalFieldOf("wrapper_key").forGetter(FramedBlockModelDefinition::wrapperKey)
    ).apply(inst, FramedBlockModelDefinition::new));

    @Override
    public Map<BlockState, BlockStateModel.UnbakedRoot> instantiate(StateDefinition<Block, BlockState> states, Supplier<String> sourceSupplier)
    {
        Map<BlockState, BlockStateModel.UnbakedRoot> models = baseModel.map(
                def -> def.instantiate(states, sourceSupplier),
                variant ->
                {
                    BlockStateModel.UnbakedRoot variantRoot = variant.asRoot();
                    return new IdentityHashMap<>(Maps.toMap(states.getPossibleStates(), _ -> variantRoot));
                }
        );

        // Fabric: initializes the state caches and fires the model wrapper registration if that didn't happen yet
        FramedModelLoadingPlugin.ensureWrappersRegistered();
        ModelWrappingHandler handler = getWrappingHandler(states.any().getBlock());
        handler.wrapAllBlockStateModels(models, auxModels);

        return models;
    }

    private ModelWrappingHandler getWrappingHandler(Block block)
    {
        if (wrapperKey.isPresent())
        {
            return ModelWrappingManager.getHandler(wrapperKey.get());
        }
        return ModelWrappingManager.getHandler(block);
    }

    @Override
    public MapCodec<FramedBlockModelDefinition> codec()
    {
        return CODEC;
    }
}
