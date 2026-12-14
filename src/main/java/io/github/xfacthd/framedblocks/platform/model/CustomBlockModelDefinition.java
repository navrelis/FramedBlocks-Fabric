package io.github.xfacthd.framedblocks.platform.model;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Stand-in for NeoForge's {@code CustomBlockModelDefinition}: a blockstate definition with a custom type.
 * Fabric has no equivalent with access to the full state definition, the implementation is driven by a
 * {@code ModelLoadingPlugin} instead.
 * <p>
 * Owner: N-B1
 */
public interface CustomBlockModelDefinition
{
    Map<BlockState, BlockStateModel.UnbakedRoot> instantiate(StateDefinition<Block, BlockState> states, Supplier<String> sourceSupplier);

    MapCodec<? extends CustomBlockModelDefinition> codec();
}
