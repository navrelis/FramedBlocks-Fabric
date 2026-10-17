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
import io.github.xfacthd.framedblocks.common.data.StateCacheBuilder;
import io.github.xfacthd.framedblocks.platform.model.CustomBlockModelDefinition;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.SingleVariant;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public record FramedBlockModelDefinition(
        Either<BlockModelDefinition, SingleVariant.Unbaked> baseModel,
        Map<String, SingleVariant.Unbaked> auxModels,
        Optional<StandaloneWrapperKey<?>> wrapperKey
) implements CustomBlockModelDefinition
{
    public static final MapCodec<FramedBlockModelDefinition> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            // TODO N-B1: NeoForge exposes the vanilla definition codec (BlockModelDefinition.VANILLA_CODEC) and the single variant map codec (SingleVariant.Unbaked.MAP_CODEC)
            Codec.mapEither(BlockModelDefinition.CODEC.fieldOf("vanilla"), SingleVariant.Unbaked.CODEC.fieldOf("base_model"))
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
                def -> instantiateVanilla(def, states, sourceSupplier),
                variant ->
                {
                    BlockStateModel.UnbakedRoot variantRoot = variant.asRoot();
                    return new IdentityHashMap<>(Maps.toMap(states.getPossibleStates(), state -> variantRoot));
                }
        );

        StateCacheBuilder.ensureStateCachesInitialized();
        ModelWrappingHandler handler = getWrappingHandler(states.any().getBlock());
        handler.reset();
        models.replaceAll((state, model) -> handler.wrapBlockModel(state, model, auxModels));

        return models;
    }

    private static Map<BlockState, BlockStateModel.UnbakedRoot> instantiateVanilla(
            BlockModelDefinition definition, StateDefinition<Block, BlockState> states, Supplier<String> sourceSupplier
    )
    {
        // TODO N-B1: relies on NeoForge's BlockModelDefinition#instantiateVanilla()
        throw new UnsupportedOperationException("TODO N-B1");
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
