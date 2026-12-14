package io.github.xfacthd.framedblocks.platform.model;

import com.mojang.blaze3d.platform.Transparency;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Objects;

/**
 * Replacement for NeoForge's {@code MutableQuad}, reduced to the operations FramedBlocks uses. The normals, colors and
 * the AO flag, which are not part of the vanilla {@link BakedQuad}, are read and written through {@link BakedQuadHelper}
 */
public class MutableQuad
{
    private final Vector3f[] positions = new Vector3f[] { new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f() };
    private final long[] uvs = new long[4];
    private final int[] normals = new int[4];
    private final int[] colors = new int[4];
    private Direction direction = Direction.DOWN;
    private BakedQuad.@Nullable MaterialInfo materialInfo;
    private boolean ambientOcclusion = true;
    @Nullable
    private BakedQuad lastSourceQuad;

    public MutableQuad()
    {
        Arrays.fill(colors, -1);
    }

    public float positionComponent(int vertexIndex, int componentIndex)
    {
        return positions[vertexIndex].get(componentIndex);
    }

    public Vector3f copyPosition(int vertexIndex, Vector3f dest)
    {
        return dest.set(positions[vertexIndex]);
    }

    public MutableQuad setPosition(int vertexIndex, Vector3fc position)
    {
        positions[vertexIndex].set(position);
        return this;
    }

    public MutableQuad setPosition(int vertexIndex, float x, float y, float z)
    {
        positions[vertexIndex].set(x, y, z);
        return this;
    }

    public MutableQuad setPositionComponent(int vertexIndex, int componentIndex, float value)
    {
        positions[vertexIndex].setComponent(componentIndex, value);
        return this;
    }

    public float uvComponent(int vertexIndex, int componentIndex)
    {
        long uv = uvs[vertexIndex];
        return componentIndex == 0 ? UVPair.unpackU(uv) : UVPair.unpackV(uv);
    }

    public long packedUv(int vertexIndex)
    {
        return uvs[vertexIndex];
    }

    public MutableQuad setUv(int vertexIndex, float u, float v)
    {
        uvs[vertexIndex] = UVPair.pack(u, v);
        return this;
    }

    public MutableQuad setPackedUv(int vertexIndex, long packedUv)
    {
        uvs[vertexIndex] = packedUv;
        return this;
    }

    public MutableQuad setUvComponent(int vertexIndex, int componentIndex, float value)
    {
        long uv = uvs[vertexIndex];
        return componentIndex == 0 ? setUv(vertexIndex, value, UVPair.unpackV(uv)) : setUv(vertexIndex, UVPair.unpackU(uv), value);
    }

    /**
     * Computes the UVs of all vertices from their positions and the direction of the quad, the sprite must be set
     */
    public MutableQuad bakeUvsFromPosition()
    {
        TextureAtlasSprite sprite = sprite();
        for (int i = 0; i < 4; i++)
        {
            Vector3f pos = positions[i];
            float u = switch (direction)
            {
                case DOWN, UP, SOUTH -> pos.x;
                case NORTH -> 1F - pos.x;
                case WEST -> pos.z;
                case EAST -> 1F - pos.z;
            };
            float v = switch (direction)
            {
                case DOWN -> 1F - pos.z;
                case UP -> pos.z;
                case NORTH, SOUTH, WEST, EAST -> 1F - pos.y;
            };
            setUv(i, sprite.getU(u), sprite.getV(v));
        }
        return this;
    }

    public Direction direction()
    {
        return direction;
    }

    public MutableQuad setDirection(Direction direction)
    {
        this.direction = direction;
        return this;
    }

    public TextureAtlasSprite sprite()
    {
        return materialInfo().sprite();
    }

    /**
     * Sets the sprite and the render layers belonging to it, resets the tint index, shade flag and light emission
     */
    public MutableQuad setSprite(Material.Baked material, Transparency transparency)
    {
        this.materialInfo = BakedQuad.MaterialInfo.of(material, transparency, -1, null, 0);
        return this;
    }

    public BakedQuad.MaterialInfo materialInfo()
    {
        return Objects.requireNonNull(materialInfo, "Quad has no material");
    }

    public int tintIndex()
    {
        return materialInfo().tintIndex();
    }

    public MutableQuad setTintIndex(int tintIndex)
    {
        BakedQuad.MaterialInfo info = materialInfo();
        return setMaterialInfo(tintIndex, info.shadeDirectionOverride(), info.lightEmission());
    }

    public boolean shade()
    {
        return materialInfo().shadeDirectionOverride() == null;
    }

    public MutableQuad setShade(boolean shade)
    {
        BakedQuad.MaterialInfo info = materialInfo();
        return setMaterialInfo(info.tintIndex(), shade ? null : Direction.UP, info.lightEmission());
    }

    public int lightEmission()
    {
        return materialInfo().lightEmission();
    }

    public MutableQuad setLightEmission(int lightEmission)
    {
        BakedQuad.MaterialInfo info = materialInfo();
        return setMaterialInfo(info.tintIndex(), info.shadeDirectionOverride(), lightEmission);
    }

    private MutableQuad setMaterialInfo(int tintIndex, @Nullable Direction shadeOverride, int lightEmission)
    {
        BakedQuad.MaterialInfo info = materialInfo();
        if (info.tintIndex() != tintIndex || info.shadeDirectionOverride() != shadeOverride || info.lightEmission() != lightEmission)
        {
            this.materialInfo = new BakedQuad.MaterialInfo(info.sprite(), info.layer(), info.itemRenderType(), info.itemGlintRenderType(), info.itemGlintSpecialRenderType(), tintIndex, shadeOverride, lightEmission);
        }
        return this;
    }

    public int packedNormal(int vertexIndex)
    {
        return normals[vertexIndex];
    }

    public MutableQuad setNormal(int vertexIndex, Vector3fc normal)
    {
        normals[vertexIndex] = BakedNormals.pack(normal.x(), normal.y(), normal.z());
        return this;
    }

    public MutableQuad setNormal(BakedNormals bakedNormals)
    {
        for (int i = 0; i < 4; i++)
        {
            normals[i] = bakedNormals.normal(i);
        }
        return this;
    }

    /**
     * Drops the explicit normals, they are derived from the vertex positions on read
     */
    public MutableQuad resetNormals()
    {
        Arrays.fill(normals, BakedNormals.UNSPECIFIED);
        return this;
    }

    public int color(int vertexIndex)
    {
        return colors[vertexIndex];
    }

    public MutableQuad setColor(int vertexIndex, int packedColor)
    {
        colors[vertexIndex] = packedColor;
        return this;
    }

    public boolean hasAmbientOcclusion()
    {
        return ambientOcclusion;
    }

    public MutableQuad setAmbientOcclusion(boolean ambientOcclusion)
    {
        this.ambientOcclusion = ambientOcclusion;
        return this;
    }

    public MutableQuad setFrom(BakedQuad quad)
    {
        lastSourceQuad = quad;
        BakedNormals bakedNormals = BakedQuadHelper.explicitNormals(quad);
        BakedColors bakedColors = BakedQuadHelper.colors(quad);
        for (int i = 0; i < 4; i++)
        {
            positions[i].set(quad.position(i));
            uvs[i] = quad.packedUV(i);
            normals[i] = bakedNormals != null ? bakedNormals.normal(i) : BakedNormals.UNSPECIFIED;
            colors[i] = bakedColors.color(i);
        }
        direction = quad.direction();
        materialInfo = quad.materialInfo();
        ambientOcclusion = BakedQuadHelper.hasAmbientOcclusion(quad);
        return this;
    }

    public BakedQuad toBakedQuad()
    {
        return BakedQuadHelper.create(
                bakePosition(0), bakePosition(1), bakePosition(2), bakePosition(3),
                uvs[0], uvs[1], uvs[2], uvs[3],
                direction,
                materialInfo(),
                BakedNormals.of(normals[0], normals[1], normals[2], normals[3]),
                BakedColors.of(colors[0], colors[1], colors[2], colors[3]),
                ambientOcclusion
        );
    }

    private Vector3fc bakePosition(int vertexIndex)
    {
        Vector3f position = positions[vertexIndex];
        // Reuse the vector of the source quad if the vertex was not moved
        if (lastSourceQuad != null && lastSourceQuad.position(vertexIndex).equals(position))
        {
            return lastSourceQuad.position(vertexIndex);
        }
        return new Vector3f(position);
    }

    public MutableQuad copy()
    {
        return copyInto(new MutableQuad());
    }

    public MutableQuad copyInto(MutableQuad dest)
    {
        for (int i = 0; i < 4; i++)
        {
            dest.positions[i].set(positions[i]);
        }
        System.arraycopy(uvs, 0, dest.uvs, 0, uvs.length);
        System.arraycopy(normals, 0, dest.normals, 0, normals.length);
        System.arraycopy(colors, 0, dest.colors, 0, colors.length);
        dest.direction = direction;
        dest.materialInfo = materialInfo;
        dest.ambientOcclusion = ambientOcclusion;
        dest.lastSourceQuad = lastSourceQuad;
        return dest;
    }

    public MutableQuad reset()
    {
        for (Vector3f position : positions)
        {
            position.set(0, 0, 0);
        }
        Arrays.fill(uvs, 0L);
        Arrays.fill(normals, BakedNormals.UNSPECIFIED);
        Arrays.fill(colors, -1);
        direction = Direction.DOWN;
        materialInfo = null;
        ambientOcclusion = true;
        lastSourceQuad = null;
        return this;
    }
}
