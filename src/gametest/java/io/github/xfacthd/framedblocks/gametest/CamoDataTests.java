package io.github.xfacthd.framedblocks.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import io.github.xfacthd.framedblocks.api.camo.CamoContainer;
import io.github.xfacthd.framedblocks.api.camo.CamoList;
import io.github.xfacthd.framedblocks.api.camo.block.SimpleBlockCamoContainer;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.data.camo.fluid.FluidCamoContainer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Camo data as written by 1.21.1 to 26.2, where block states are {@code {Name, Properties}} */
public class CamoDataTests
{
    private static final BlockPos POS = new BlockPos(1, 1, 1);
    private static final String OLD_IRON = "{state:{Name:\"minecraft:iron_block\"},type:\"framedblocks_fabric:block\"}";
    private static final String OLD_GRATE = "{state:{Name:\"minecraft:waxed_exposed_copper_grate\",Properties:{waterlogged:\"true\"}},type:\"framedblocks_fabric:block\"}";
    private static final String OLD_LOG = "{state:{Name:\"minecraft:mangrove_wood\",Properties:{axis:\"z\"}},type:\"framedblocks_fabric:block\"}";
    private static final String NEW_LOG = "{state:{id:\"minecraft:mangrove_wood\",properties:{axis:\"z\"}},type:\"framedblocks_fabric:block\"}";
    private static final String UNKNOWN = "{state:{Name:\"minecraft:no_such_block\"},type:\"framedblocks_fabric:block\"}";
    private static final String WATER = "{fluid:\"minecraft:water\",type:\"framedblocks_fabric:fluid\"}";
    private static final String LAVA = "{fluid:\"minecraft:lava\",flow_dir:\"north\",type:\"framedblocks_fabric:fluid\"}";

    @GameTest
    public void oldBlockStateCamoLoadsInBlockEntity(GameTestHelper helper)
    {
        assertState(helper, loadCamo(helper, OLD_IRON), Blocks.IRON_BLOCK.defaultBlockState());
        assertState(helper, loadCamo(helper, OLD_GRATE),
                waterloggedGrate());
        assertState(helper, loadCamo(helper, OLD_LOG), mangroveZ());
        helper.succeed();
    }

    @GameTest
    public void oldBlockStateCamoLoadsInItemStack(GameTestHelper helper)
    {
        String stackData = "{id:\"framedblocks_fabric:framed_cube\",count:1,components:{\"framedblocks_fabric:camo_list\":["
                + OLD_IRON + "," + OLD_GRATE + "," + WATER + "]}}";
        ItemStack stack = ItemStack.CODEC
                .parse(helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE), parse(stackData))
                .getOrThrow();
        CamoList camos = stack.getOrDefault(FBContent.DC_TYPE_CAMO_LIST.value(), CamoList.EMPTY);
        assertState(helper, camos.getCamo(0), Blocks.IRON_BLOCK.defaultBlockState());
        assertState(helper, camos.getCamo(1),
                waterloggedGrate());
        helper.assertTrue(camos.getCamo(2) instanceof FluidCamoContainer, "Water camo missing");
        helper.succeed();
    }

    @GameTest
    public void fluidCamoLoads(GameTestHelper helper)
    {
        helper.assertTrue(loadCamo(helper, WATER) instanceof FluidCamoContainer water && water.getFluid() == Fluids.WATER, "Water camo missing");
        helper.assertTrue(
                loadCamo(helper, LAVA) instanceof FluidCamoContainer lava && lava.getFluid() == Fluids.LAVA && lava.getFlowDirection() == Direction.NORTH,
                "Lava camo missing"
        );
        helper.succeed();
    }

    @GameTest
    public void newBlockStateCamoLoads(GameTestHelper helper)
    {
        assertState(helper, loadCamo(helper, NEW_LOG), mangroveZ());
        helper.succeed();
    }

    @GameTest
    public void unknownBlockGivesEmptyCamo(GameTestHelper helper)
    {
        helper.assertTrue(loadCamo(helper, UNKNOWN).isEmpty(), "Unknown block must give an empty camo");
        helper.succeed();
    }

    @GameTest
    public void oldBlockStateCamoIsSavedInNewForm(GameTestHelper helper)
    {
        loadCamo(helper, OLD_LOG);
        CompoundTag saved = blockEntity(helper).saveWithoutMetadata(helper.getLevel().registryAccess());
        CompoundTag expected = parse(NEW_LOG);
        helper.assertTrue(expected.equals(saved.getCompoundOrEmpty("camo")), "Saved camo: " + saved.get("camo"));
        helper.succeed();
    }

    private static BlockState waterloggedGrate()
    {
        return BuiltInRegistries.BLOCK.getValue(Identifier.parse("minecraft:waxed_exposed_copper_grate"))
                .defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
    }

    private static BlockState mangroveZ()
    {
        return Blocks.MANGROVE_WOOD.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z);
    }

    private static FramedBlockEntity blockEntity(GameTestHelper helper)
    {
        return (FramedBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(POS));
    }

    private static CamoContainer<?, ?> loadCamo(GameTestHelper helper, String camo)
    {
        helper.setBlock(POS, FBContent.BLOCK_FRAMED_CUBE.value());
        CompoundTag tag = new CompoundTag();
        tag.put("camo", parse(camo));
        FramedBlockEntity be = blockEntity(helper);
        be.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
        return be.getCamo();
    }

    private static void assertState(GameTestHelper helper, CamoContainer<?, ?> camo, BlockState expected)
    {
        BlockState actual = camo instanceof SimpleBlockCamoContainer block ? block.getState() : null;
        helper.assertTrue(actual == expected, "Expected " + expected + ", got " + actual);
    }

    private static CompoundTag parse(String snbt)
    {
        try
        {
            return TagParser.parseCompoundFully(snbt);
        }
        catch (CommandSyntaxException e)
        {
            throw new IllegalStateException(e);
        }
    }
}
