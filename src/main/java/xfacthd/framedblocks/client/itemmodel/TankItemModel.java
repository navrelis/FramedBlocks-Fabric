package xfacthd.framedblocks.client.itemmodel;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.util.Utils;
import xfacthd.framedblocks.client.render.item.TankItemRenderer;
import xfacthd.framedblocks.common.FBContent;

/**
 * The framed block model of the tank with the tank contents rendered on top of it
 */
public record TankItemModel(ItemModel baseModel, TankItemRenderer renderer) implements ItemModel
{
    @Override
    public void update(
            ItemStackRenderState renderState,
            ItemStack stack,
            ItemModelResolver resolver,
            ItemDisplayContext ctx,
            @Nullable ClientLevel level,
            @Nullable LivingEntity entity,
            int seed
    )
    {
        baseModel.update(renderState, stack, resolver, ctx, level, entity, seed);
        BlockState state = ((IFramedBlock) FBContent.BLOCK_FRAMED_TANK.value()).getItemModelSource();
        renderState.newLayer().setupSpecialModel(renderer, stack, Minecraft.getInstance().getBlockRenderer().getBlockModel(state));
    }

    public record Unbaked(ItemModel.Unbaked base) implements ItemModel.Unbaked
    {
        public static final ResourceLocation ID = Utils.rl("tank");
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                ItemModels.CODEC.fieldOf("base").forGetter(Unbaked::base)
        ).apply(inst, Unbaked::new));

        @Override
        public ItemModel bake(ItemModel.BakingContext context)
        {
            return new TankItemModel(base.bake(context), new TankItemRenderer());
        }

        @Override
        public void resolveDependencies(Resolver resolver)
        {
            base.resolveDependencies(resolver);
        }

        @Override
        public MapCodec<Unbaked> type()
        {
            return CODEC;
        }
    }
}
