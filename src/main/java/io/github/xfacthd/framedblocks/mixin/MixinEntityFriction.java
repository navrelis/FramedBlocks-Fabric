package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patches to {@link ItemEntity#tick()} and {@link ExperienceOrb#tick()} which replace the
 * block-only {@code Block#getFriction()} of the block below the entity with the position and entity sensitive
 * {@code IBlockExtension#getFriction()}. Only framed blocks are diverted, the friction of all other blocks is the
 * unmodified result of the vanilla call
 */
@Mixin({ ItemEntity.class, ExperienceOrb.class })
public class MixinEntityFriction
{
    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F")
    )
    private float framedblocks$getPositionalFriction(Block block, Operation<Float> original)
    {
        return BlockHooks.getFrictionBelow((Entity) (Object) this, block, original.call(block));
    }
}
