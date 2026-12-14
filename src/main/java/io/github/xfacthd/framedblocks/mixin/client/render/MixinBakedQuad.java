package io.github.xfacthd.framedblocks.mixin.client.render;

import io.github.xfacthd.framedblocks.platform.model.BakedColors;
import io.github.xfacthd.framedblocks.platform.model.BakedNormals;
import io.github.xfacthd.framedblocks.platform.model.BakedQuadExtension;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Adds the data NeoForge patched into the {@link BakedQuad} record (explicit normals, per-vertex colors, per-quad AO
 * flag) as plain unique fields. The record components, {@code equals()} and {@code hashCode()} are untouched, the
 * fields are written by {@code BakedQuadHelper#create} directly after construction
 */
@Mixin(BakedQuad.class)
public abstract class MixinBakedQuad implements BakedQuadExtension
{
    @Unique
    @Nullable
    private BakedNormals framedblocks$normals;
    @Unique
    @Nullable
    private BakedColors framedblocks$colors;
    @Unique
    private boolean framedblocks$noAo;

    @Override
    @Nullable
    public BakedNormals framedblocks$getNormals()
    {
        return framedblocks$normals;
    }

    @Override
    public void framedblocks$setNormals(@Nullable BakedNormals normals)
    {
        this.framedblocks$normals = normals;
    }

    @Override
    @Nullable
    public BakedColors framedblocks$getColors()
    {
        return framedblocks$colors;
    }

    @Override
    public void framedblocks$setColors(@Nullable BakedColors colors)
    {
        this.framedblocks$colors = colors;
    }

    @Override
    public boolean framedblocks$hasAmbientOcclusion()
    {
        return !framedblocks$noAo;
    }

    @Override
    public void framedblocks$setAmbientOcclusion(boolean ao)
    {
        this.framedblocks$noAo = !ao;
    }
}
