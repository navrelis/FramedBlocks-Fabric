package io.github.xfacthd.framedblocks.platform.model;

import org.jspecify.annotations.Nullable;

/**
 * Duck interface implemented on the vanilla {@link net.minecraft.client.renderer.block.model.BakedQuad} record by
 * {@code mixin.client.render.MixinBakedQuad}. Carries the data NeoForge added to the record (explicit per-vertex
 * normals and colors, per-quad ambient occlusion flag).
 * <p>
 * Do not use directly, go through {@link BakedQuadHelper}. The setters must only be called right after the quad was
 * created and before it is published to other threads (the fields are plain, not volatile).
 * <p>
 * Owner: N-B1
 */
public interface BakedQuadExtension
{
    /**
     * {@return the explicit normals of this quad or {@code null} if none were set (vanilla quads)}
     */
    @Nullable
    BakedNormals framedblocks$getNormals();

    void framedblocks$setNormals(@Nullable BakedNormals normals);

    /**
     * {@return the per-vertex colors of this quad or {@code null} if none were set (vanilla quads, all white)}
     */
    @Nullable
    BakedColors framedblocks$getColors();

    void framedblocks$setColors(@Nullable BakedColors colors);

    /**
     * {@return false if ambient occlusion is explicitly disabled for this quad}
     */
    boolean framedblocks$hasAmbientOcclusion();

    void framedblocks$setAmbientOcclusion(boolean ao);
}
