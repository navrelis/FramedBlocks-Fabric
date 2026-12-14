package xfacthd.framedblocks.mixin.light;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xfacthd.framedblocks.platform.light.AuxLightHolder;
import xfacthd.framedblocks.platform.light.AuxLightMap;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Adds the glowing framed blocks to the light sources of a chunk which is lit from scratch, vanilla only finds
 * blocks whose state emits light
 */
@Mixin({ LevelChunk.class, ProtoChunk.class })
public class MixinChunkLights
{
    @ModifyReturnValue(method = "getLights", at = @At("RETURN"))
    private Stream<BlockPos> framedblocks$addGlowingFramedBlocks(Stream<BlockPos> original)
    {
        AuxLightMap lights = ((AuxLightHolder) this).framedblocks$getAuxLight();
        if (lights == null)
        {
            return original;
        }

        List<BlockPos> positions = new ArrayList<>();
        lights.forEach((pos, value) -> positions.add(BlockPos.of(pos)));
        return Stream.concat(original, positions.stream()).distinct();
    }
}
