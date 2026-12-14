package io.github.xfacthd.framedblocks.platform.model;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Stand-ins for the NeoForge {@code ModelEvent}s used by upstream. The events are dispatched through
 * {@link io.github.xfacthd.framedblocks.platform.event.ModEvents} by the model loading plugin
 * <p>
 * Owner: N-B1
 */
public final class ModelEvent
{
    /**
     * Collects the standalone models which are to be loaded in addition to the ones referenced by blockstates and items
     */
    public static final class RegisterStandalone
    {
        private final BiConsumer<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> registrar;

        public RegisterStandalone(BiConsumer<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> registrar)
        {
            this.registrar = registrar;
        }

        public <T> void register(StandaloneModelKey<T> key, UnbakedStandaloneModel<T> model)
        {
            registrar.accept(key, model);
        }
    }

    /**
     * Fired when all block state models were baked
     */
    public static final class BakingCompleted
    {
        private final BakingResult result;

        public BakingCompleted(BakingResult result)
        {
            this.result = result;
        }

        public BakingResult getBakingResult()
        {
            return result;
        }
    }

    public record BakingResult(Map<BlockState, BlockStateModel> blockStateModels) { }

    private ModelEvent() { }
}
