package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.common.block.rail.IPoweredRailBlock;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mirrors NeoForge's patches of {@link PoweredRailBlock}: the shape is read through the shape property of the rail
 * block ({@link BaseRailBlock#getShapeProperty()}) instead of the hard-coded {@code SHAPE} (framed rail slopes use their
 * own ascending shape property) and rails connect to rails of the same kind ({@link IPoweredRailBlock#getRailKind(Block)},
 * vanilla compares the block identity, NeoForge compares {@code isActivatorRail()})
 */
@Mixin(PoweredRailBlock.class)
public abstract class MixinPoweredRailBlock
{
    @WrapOperation(
            method = { "findPoweredRailSignal", "isSameRailWithPower", "updateState" },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"
            )
    )
    private Comparable<?> framedblocks$useShapePropertyOfBlock(BlockState state, Property<?> property, Operation<Comparable<?>> original)
    {
        if (property == PoweredRailBlock.SHAPE && state.getBlock() instanceof BaseRailBlock rail)
        {
            property = rail.getShapeProperty();
        }
        return original.call(state, property);
    }

    @WrapOperation(
            method = "isSameRailWithPower",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")
    )
    private boolean framedblocks$connectToRailsOfSameKind(BlockState state, Block self, Operation<Boolean> original)
    {
        if (original.call(state, self))
        {
            return true;
        }
        int kind = IPoweredRailBlock.getRailKind(self);
        return kind != IPoweredRailBlock.KIND_NONE && kind == IPoweredRailBlock.getRailKind(state.getBlock());
    }
}
