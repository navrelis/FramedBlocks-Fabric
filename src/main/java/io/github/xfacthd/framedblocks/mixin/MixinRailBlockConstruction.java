package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DetectorRailBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Makes the vanilla rail block classes usable as base classes for the framed rail slopes, which use their own
 * {@code ascending_rail_shape} property ({@link BaseRailBlock#getShapeProperty()}) instead of the vanilla
 * {@code shape} property.
 * <p>
 * Vanilla hard-codes the static {@code SHAPE} property in two places which NeoForge patches to be overridable
 * ({@code registerDefaultState()} hook and {@code getShapeProperty()}), both break the framed rail slopes on Fabric:
 * <ul>
 *     <li>The constructors of {@link RailBlock}, {@link PoweredRailBlock} and {@link DetectorRailBlock} register a
 *     default state with {@code SHAPE}, {@code POWERED} and {@code WATERLOGGED}. The state definition of a framed
 *     rail slope does not contain {@code SHAPE}, so {@code BlockState#setValue()} throws
 *     {@code IllegalArgumentException: Cannot set property ... as it does not exist} while the block is constructed.
 *     {@code setValue()} calls for properties which the state does not have are skipped instead. The remaining default
 *     values are completed by the framed constructors ({@code POWERED}) and
 *     {@code BlockUtils#configureStandardProperties()} ({@code WATERLOGGED} and the framed properties), the shape
 *     property keeps the first value of its value set</li>
 *     <li>{@code createBlockStateDefinition()} adds the static {@code SHAPE} property. It is replaced with
 *     {@link BaseRailBlock#getShapeProperty()}, which is the same property for all vanilla rails and the ascending
 *     rail shape property for framed rail slopes (only relevant for subclasses which call {@code super}, i.e. the
 *     framed detector rail slope)</li>
 * </ul>
 * Behaviour of vanilla rails is unchanged: all properties exist on their states and {@code getShapeProperty()} returns
 * {@code SHAPE}. Rail behaviour (power propagation, rail shape validation, minecart logic) is not touched here, that
 * is owned by N-C4b
 */
@Mixin({ RailBlock.class, PoweredRailBlock.class, DetectorRailBlock.class })
public abstract class MixinRailBlockConstruction
{
    @WrapOperation(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;setValue(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;"
            )
    )
    private Object framedblocks$skipMissingDefaultStateProperties(
            BlockState state, Property<?> property, Comparable<?> value, Operation<Object> original
    )
    {
        return state.hasProperty(property) ? original.call(state, property, value) : state;
    }

    @WrapOperation(
            method = "createBlockStateDefinition",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/StateDefinition$Builder;add([Lnet/minecraft/world/level/block/state/properties/Property;)Lnet/minecraft/world/level/block/state/StateDefinition$Builder;"
            )
    )
    private StateDefinition.Builder<?, ?> framedblocks$useShapePropertyOfBlock(
            StateDefinition.Builder<?, ?> builder, Property<?>[] properties, Operation<StateDefinition.Builder<?, ?>> original
    )
    {
        // The shape property is always the first entry, see RailBlock, PoweredRailBlock and DetectorRailBlock
        Property<?>[] newProperties = properties.clone();
        newProperties[0] = ((BaseRailBlock) (Object) this).getShapeProperty();
        return original.call(builder, newProperties);
    }
}
