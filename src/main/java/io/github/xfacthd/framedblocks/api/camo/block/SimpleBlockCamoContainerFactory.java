package io.github.xfacthd.framedblocks.api.camo.block;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.transfer.ItemAccess;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Basic block camo container factory for simple camos based on only a {@link BlockState} which only need minimal
 * context to be applied and removed. Camos using this factory must be trivially droppable (i.e. they must not require
 * consumption of an item during removal or any player or level context for dropping)
 */
public abstract class SimpleBlockCamoContainerFactory extends AbstractBlockCamoContainerFactory<SimpleBlockCamoContainer>
{
    public static final Component MSG_BLOCK_ENTITY = Utils.translate("msg", "camo.block_entity");
    public static final Component MSG_NON_SOLID = Utils.translate("msg", "camo.non_solid");
    // Also reads {Name, Properties}, written before 26.3: vanilla's data fixer does not reach mod data
    private static final Codec<BlockState> STATE_CODEC = Codec.of(BlockState.CODEC, new Decoder<>()
    {
        @Override
        public <T> DataResult<Pair<BlockState, T>> decode(DynamicOps<T> ops, T input)
        {
            Dynamic<T> data = new Dynamic<>(ops, input).renameField("Name", "id").renameField("Properties", "properties");
            return BlockState.CODEC.decode(ops, data.getValue());
        }
    });

    private final MapCodec<SimpleBlockCamoContainer> codec = STATE_CODEC
            .xmap(state -> new SimpleBlockCamoContainer(state, this), SimpleBlockCamoContainer::getState).fieldOf("state");
    private final StreamCodec<ByteBuf, SimpleBlockCamoContainer> streamCodec = ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY)
            .map(state -> new SimpleBlockCamoContainer(state, this), SimpleBlockCamoContainer::getState);
    private final BlockCamoCraftingHandler craftingHandler = new BlockCamoCraftingHandler(this);

    @Override
    public ItemStack dropCamo(SimpleBlockCamoContainer container)
    {
        return new ItemStack(container.getState().getBlock());
    }

    @Nullable
    @Override
    public BlockCamoCraftingHandler getCraftingHandler()
    {
        return craftingHandler;
    }

    @Override
    protected final SimpleBlockCamoContainer createContainer(BlockState camoState, Level level, BlockPos pos, Player player, ItemAccess itemAccess)
    {
        return new SimpleBlockCamoContainer(camoState, this);
    }

    @Override
    protected final SimpleBlockCamoContainer copyContainerWithState(SimpleBlockCamoContainer original, BlockState newCamoState)
    {
        return new SimpleBlockCamoContainer(newCamoState, this);
    }

    @Override
    protected final ItemStack createItemStack(Level level, BlockPos pos, Player player, ItemAccess itemAccess, SimpleBlockCamoContainer container)
    {
        return dropCamo(container);
    }

    @Override
    public final boolean canTriviallyConvertToItemStack()
    {
        return true;
    }

    @Override
    protected final void writeToNetwork(ValueOutput valueOutput, SimpleBlockCamoContainer container)
    {
        valueOutput.putInt("state", Block.getId(container.getState()));
    }

    @Override
    protected final SimpleBlockCamoContainer readFromNetwork(ValueInput valueInput)
    {
        return new SimpleBlockCamoContainer(Block.stateById(valueInput.getIntOr("state", -1)), this);
    }

    @Override
    public final MapCodec<SimpleBlockCamoContainer> codec()
    {
        return codec;
    }

    @Override
    public final StreamCodec<? super RegistryFriendlyByteBuf, SimpleBlockCamoContainer> streamCodec()
    {
        return streamCodec;
    }
}
