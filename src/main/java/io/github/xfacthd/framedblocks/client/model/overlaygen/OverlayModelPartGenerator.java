package io.github.xfacthd.framedblocks.client.model.overlaygen;

import com.google.common.base.Preconditions;
import io.github.xfacthd.framedblocks.api.model.ExtendedBlockModelPart;
import io.github.xfacthd.framedblocks.api.model.data.QuadMapBuilder;
import io.github.xfacthd.framedblocks.api.model.geometry.OverlayPartGenerator;
import io.github.xfacthd.framedblocks.api.model.util.ModelUtils;
import io.github.xfacthd.framedblocks.client.model.QuadMapImpl;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Predicate;

public final class OverlayModelPartGenerator implements OverlayPartGenerator
{
    private final ObjectList<ExtendedBlockModelPart> staticParts;
    private final boolean forceEmissive;
    private final TriState ambientOcclusion;
    private final ObjectList<ExtendedBlockModelPart> generatedParts = new ObjectArrayList<>();
    private boolean flushed = false;

    public OverlayModelPartGenerator(ObjectList<ExtendedBlockModelPart> staticParts, boolean forceEmissive, TriState ambientOcclusion)
    {
        this.staticParts = staticParts;
        this.forceEmissive = forceEmissive;
        this.ambientOcclusion = ambientOcclusion;
    }

    @Override
    public void generate(
            @Nullable Direction[] cullfaces,
            SpriteGetter spriteGetter,
            TextureAtlasSprite primarySprite,
            Predicate<Direction> normalFilter,
            RenderType renderType,
            @Nullable BlockState shaderState
    )
    {
        Preconditions.checkState(!flushed, "OverlayPartGenerator was already flushed");

        QuadMapBuilder quadMap = new QuadMapImpl();
        boolean hasQuads = false;
        for (BlockModelPart part : staticParts)
        {
            for (Direction side : cullfaces)
            {
                ArrayList<BakedQuad> outQuads = quadMap.getOrCreate(side);
                OverlayQuadGenerator.generate(part.getQuads(side), outQuads, spriteGetter, normalFilter, forceEmissive);
                hasQuads |= !outQuads.isEmpty();
            }
        }
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/overlaygen/OverlayModelPartGenerator.java
        if (hasQuads)
        {
            generatedParts.add(ModelUtils.makeModelPart(quadMap, ambientOcclusion, primarySprite, chunkLayer, shaderState));
        }
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
        generatedParts.add(ModelUtils.makeModelPart(quadMap, ambientOcclusion, primarySprite, chunkLayer, shaderState));
=======
        generatedParts.add(ModelUtils.makeModelPart(quadMap, ambientOcclusion, primarySprite, renderType, shaderState));
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
    }

    public void flush()
    {
        flushed = true;
        staticParts.addAll(generatedParts);
    }
}
