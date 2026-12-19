package xfacthd.framedblocks.api.util;

import net.minecraft.world.item.ItemDisplayContext;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.*;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.VoxelShape;
import xfacthd.framedblocks.platform.Platform;
import xfacthd.framedblocks.platform.registry.RegistryObject;
import xfacthd.framedblocks.platform.registry.ForgeRegistries;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import xfacthd.framedblocks.api.block.FramedBlockEntity;
import xfacthd.framedblocks.api.block.FramedProperties;
import xfacthd.framedblocks.api.camo.CamoContainer;
import xfacthd.framedblocks.api.camo.EmptyCamoContainer;
import xfacthd.framedblocks.api.shapes.ShapeUtils;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

public final class Utils
{
    private static final Direction[] DIRECTIONS = Direction.values();
    public static void forHorizontalDirections(java.util.function.Consumer<Direction> consumer)
    {
        for (Direction dir : Direction.Plane.HORIZONTAL)
        {
            consumer.accept(dir);
        }
    }

    public static final TagKey<Block> FRAMEABLE = blockTag("frameable");
    public static final TagKey<Block> BLACKLIST = blockTag("blacklisted");
    /**Allow other mods to whitelist their BEs, circumventing the config setting*/
    public static final TagKey<Block> BE_WHITELIST = blockTag("blockentity_whitelisted");
    public static final TagKey<Block> CAMO_SUSTAIN_PLANT = blockTag("camo_sustain_plant");
    public static final TagKey<Item> WRENCH = itemTag("c", "wrenches");
    /** Allow other mods to add items that temporarily disable intangibility to allow interaction with the targeted block */
    public static final TagKey<Item> DISABLE_INTANGIBLE = itemTag("disable_intangible");
    /**
     * Determine the closest edge ("cross" quadrant) of the face with the given normal that the given hit position is at
     * @param face The normal of the face that was hit
     * @param hitVec The absolute or block-relative hit position
     * @return the direction pointing from the face's center to the closest edge
     */
    public static Direction getDirByCross(Direction face, Vec3 hitVec)
    {
        hitVec = fraction(hitVec);

        if (isY(face))
        {
            double x = hitVec.x() - .5;
            double z = hitVec.z() - .5;
            if (Math.max(Math.abs(x), Math.abs(z)) == Math.abs(x))
            {
                return x > 0 ? Direction.EAST : Direction.WEST;
            }
            else
            {
                return z > 0 ? Direction.SOUTH : Direction.NORTH;
            }
        }
        else
        {
            double xz = (isX(face) ? hitVec.z() : hitVec.x()) - .5;
            double y = hitVec.y() - .5;

            if (Math.max(Math.abs(xz), Math.abs(y)) == Math.abs(xz))
            {
                if (isX(face))
                {
                    return xz < 0 ? Direction.NORTH : Direction.SOUTH;
                }
                else
                {
                    return (xz < 0) ? Direction.WEST : Direction.EAST;
                }
            }
            else
            {
                return y < 0 ? Direction.DOWN : Direction.UP;
            }
        }
    }

    /**
     * Determine the closest corner quadrant of the face with the given normal that the given hit position is at.
     * The returned direction is one of the two edge directions making up the corner
     * @param face The normal of the face that was hit
     * @param hitVec The absolute or block-relative hit position
     */
    public static Direction getDirByCorner(Direction face, Vec3 hitVec)
    {
        hitVec = fraction(hitVec);

        if (isY(face))
        {
            double x = hitVec.x() - .5;
            double z = hitVec.z() - .5;
            if (z < 0)
            {
                return x > 0 ? Direction.EAST : Direction.NORTH;
            }
            else
            {
                return x > 0 ? Direction.SOUTH : Direction.WEST;
            }
        }
        else
        {
            double xz = fractionInDir(hitVec, face.getClockWise()) - .5;
            double y = hitVec.y() - .5;
            if (y > 0)
            {
                if (xz > 0)
                {
                    return face.getClockWise();
                }
                else
                {
                    return Direction.UP;
                }
            }
            else
            {
                if (xz > 0)
                {
                    return Direction.DOWN;
                }
                else
                {
                    return face.getCounterClockWise();
                }
            }
        }
    }


    public static final RegistryObject<Item> FRAMED_HAMMER = RegistryObject.create(
            Utils.rl("framed_hammer"), ForgeRegistries.ITEMS
    );
    public static final RegistryObject<Item> FRAMED_WRENCH = RegistryObject.create(
            Utils.rl("framed_wrench"), ForgeRegistries.ITEMS
    );
    public static final RegistryObject<Item> FRAMED_KEY = RegistryObject.create(
            Utils.rl("framed_key"), ForgeRegistries.ITEMS
    );
    public static final RegistryObject<Item> FRAMED_SCREWDRIVER = RegistryObject.create(
            Utils.rl("framed_screwdriver"), ForgeRegistries.ITEMS
    );
    public static final RegistryObject<Item> FRAMED_REINFORCEMENT = RegistryObject.create(
            Utils.rl("framed_reinforcement"), ForgeRegistries.ITEMS
    );

    private static final Long2ObjectMap<Direction> DIRECTION_BY_NORMAL = Arrays.stream(Direction.values())
            .collect(Collectors.toMap(
                    side -> new BlockPos(side.getNormal()).asLong(),
                    Function.identity(),
                    (sideA, sideB) -> { throw new IllegalArgumentException("Duplicate keys"); },
                    Long2ObjectOpenHashMap::new
            ));

    /**
     * @deprecated Use {@link ShapeUtils#rotateShape(Direction, Direction, VoxelShape)} for terminal rotations and
     * {@link ShapeUtils#rotateShapeUnoptimized(Direction, Direction, VoxelShape)} for non-terminal rotations instead
     */
    @Deprecated(forRemoval = true, since = "1.20.1")
    public static VoxelShape rotateShape(Direction from, Direction to, VoxelShape shape)
    {
        return ShapeUtils.rotateShape(from, to, shape);
    }

    public static Vec3 fraction(Vec3 vec)
    {
        return new Vec3(
                vec.x() - Math.floor(vec.x()),
                vec.y() - Math.floor(vec.y()),
                vec.z() - Math.floor(vec.z())
        );
    }

    /**
     * Calculate how far into the block the coordinate of the given direction's axis points in the given direction
     */
    public static double fractionInDir(Vec3 vec, Direction dir)
    {
        double coord = switch (dir.getAxis())
        {
            case X -> vec.x;
            case Y -> vec.y;
            case Z -> vec.z;
        };
        coord = coord - Math.floor(coord);
        return isPositive(dir) ? coord : (1D - coord);
    }

    /**
     * Check if the left hand value is lower than the right hand value.
     * If the difference between the two values is smaller than {@code 1.0E-5F},
     * the result will be {@code false}
     * @return Returns true when the left hand value is lower than the right hand value,
     *         accounting for floating point precision issues
     */
    public static boolean isLower(float lhs, float rhs)
    {
        if (Mth.equal(lhs, rhs))
        {
            return false;
        }
        return lhs < rhs;
    }

    /**
     * Check if the left hand value is higher than the right hand value.
     * If the difference between the two values is smaller than {@code 1.0E-5F},
     * the result will be {@code false}
     * @return Returns true when the left hand value is higher than the right hand value,
     *         accounting for floating point precision issues
     */
    public static boolean isHigher(float lhs, float rhs)
    {
        if (Mth.equal(lhs, rhs))
        {
            return false;
        }
        return lhs > rhs;
    }

    @SuppressWarnings("unchecked")
    public static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createBlockEntityTicker(
            BlockEntityType<A> type, BlockEntityType<E> actualType, BlockEntityTicker<? super E> ticker
    )
    {
        return actualType == type ? (BlockEntityTicker<A>)ticker : null;
    }

    public static MutableComponent translate(String prefix, String postfix, Object... arguments)
    {
        return Component.translatable(translationKey(prefix, postfix), arguments);
    }

    public static MutableComponent translate(String prefix, String postfix)
    {
        return Component.translatable(translationKey(prefix, postfix));
    }

    public static String translationKey(String prefix, String postfix)
    {
        String key = "";
        if (prefix != null)
        {
            key = prefix + ".";
        }
        key += FramedConstants.MOD_ID;
        if (postfix != null)
        {
            key += "." + postfix;
        }
        return key;
    }

    public static String translateConfig(String type, String key)
    {
        return translationKey("config", type + "." + key);
    }

    public static <T extends Enum<T> & StringRepresentable> Component[] buildEnumTranslations(
            String prefix, String postfix, T[] values, ChatFormatting... formatting
    )
    {
        return Arrays.stream(values)
                .map(v -> translate(prefix, postfix + "." + v.getSerializedName()))
                .map(c -> c.withStyle(formatting))
                .toArray(Component[]::new);
    }

    public static <T extends Enum<T>> Component[] bindEnumTranslation(
            String key, T[] values, Component[] valueTranslations
    )
    {
        Preconditions.checkArgument(
                values.length == valueTranslations.length, "Value and translation arrays must have the same length"
        );
        Component[] components = new Component[values.length];
        for (T v : values)
        {
            components[v.ordinal()] = Component.translatable(key, valueTranslations[v.ordinal()]);
        }
        return components;
    }

    public static BlockEntity getBlockEntitySafe(BlockGetter blockGetter, BlockPos pos)
    {
        if (blockGetter instanceof Level level)
        {
            return level.getChunkAt(pos).getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
        }
        else if (blockGetter instanceof LevelChunk chunk)
        {
            return chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
        }
        else if (Platform.isClient())
        {
            return ClientUtils.getBlockEntitySafe(blockGetter, pos);
        }
        return null;
    }

    public static boolean isPositive(Direction dir)
    {
        return dir.getAxisDirection() == Direction.AxisDirection.POSITIVE;
    }

    public static boolean isX(Direction dir)
    {
        return dir.getAxis() == Direction.Axis.X;
    }

    public static boolean isY(Direction dir)
    {
        return dir.getAxis() == Direction.Axis.Y;
    }

    public static boolean isZ(Direction dir)
    {
        return dir.getAxis() == Direction.Axis.Z;
    }

    public static Direction dirByNormal(BlockPos normal)
    {
        return DIRECTION_BY_NORMAL.get(normal.asLong());
    }

    public static Direction dirByNormal(int x, int y, int z)
    {
        return DIRECTION_BY_NORMAL.get(BlockPos.asLong(x, y, z));
    }

    public static Direction.Axis nextAxisNotEqualTo(Direction.Axis axis, Direction.Axis except)
    {
        Direction.Axis[] axes = Direction.Axis.VALUES;
        do
        {
            axis = axes[(axis.ordinal() + 1) % axes.length];
        }
        while (axis == except);

        return axis;
    }

    /**
     * Mirrors a block that is oriented towards a face of the block space.
     * @param state The {@link BlockState} to mirror
     * @param mirror The {@link Mirror} to apply to the state
     * @apiNote The given state must have the {@link FramedProperties#FACING_HOR} property
     */
    public static BlockState mirrorFaceBlock(BlockState state, Mirror mirror)
    {
        return mirrorFaceBlock(state, FramedProperties.FACING_HOR, mirror);
    }

    /**
     * Mirrors a block that is oriented towards a face of the block space
     * @param state The {@link BlockState} to mirror
     * @param property The {@link DirectionProperty} that should be mirrored on the given state
     * @param mirror The {@link Mirror} to apply to the state
     * @apiNote The given property must support at least all four cardinal directions
     */
    public static BlockState mirrorFaceBlock(BlockState state, DirectionProperty property, Mirror mirror)
    {
        if (mirror == Mirror.NONE)
        {
            return state;
        }

        Direction dir = state.getValue(property);
        //Y directions are inherently ignored
        if ((mirror == Mirror.FRONT_BACK && isX(dir)) || (mirror == Mirror.LEFT_RIGHT && isZ(dir)))
        {
            return state.setValue(property, dir.getOpposite());
        }
        return state;
    }

    /**
     * Mirrors a block that is oriented into a corner of the block space.
     * @param state The {@link BlockState} to mirror
     * @param mirror The {@link Mirror} to apply to the state
     * @apiNote The given state must have the {@link FramedProperties#FACING_HOR} property
     */
    public static BlockState mirrorCornerBlock(BlockState state, Mirror mirror)
    {
        return mirrorCornerBlock(state, FramedProperties.FACING_HOR, mirror);
    }

    /**
     * Mirrors a block that is oriented into a corner of the block space
     * @param state The {@link BlockState} to mirror
     * @param property The {@link DirectionProperty} that should be mirrored on the given state
     * @param mirror The {@link Mirror} to apply to the state
     * @apiNote The given property must support at least all four cardinal directions
     */
    public static BlockState mirrorCornerBlock(BlockState state, DirectionProperty property, Mirror mirror)
    {
        if (mirror == Mirror.NONE)
        {
            return state;
        }

        Direction dir = state.getValue(property);
        if (isY(dir))
        {
            return state;
        }

        if (mirror == Mirror.LEFT_RIGHT)
        {
            dir = switch (dir)
            {
                case NORTH -> Direction.WEST;
                case EAST -> Direction.SOUTH;
                case SOUTH -> Direction.EAST;
                case WEST -> Direction.NORTH;
                default -> throw new IllegalArgumentException("Unreachable!");
            };
        }
        else
        {
            dir = switch (dir)
            {
                case NORTH -> Direction.EAST;
                case EAST -> Direction.NORTH;
                case SOUTH -> Direction.WEST;
                case WEST -> Direction.SOUTH;
                default -> throw new IllegalArgumentException("Unreachable!");
            };
        }
        return state.setValue(property, dir);
    }

    public static <T> List<T> concat(List<T> listOne, List<T> listTwo)
    {
        List<T> list = new ArrayList<>(listOne.size() + listTwo.size());
        list.addAll(listOne);
        list.addAll(listTwo);
        return List.copyOf(list);
    }

    /**
     * Copy all elements from the source list to the destination list
     * (Significantly faster than {@link ArrayList#addAll(Collection)} in benchmarks)
     */
    @SuppressWarnings({ "UseBulkOperation", "ForLoopReplaceableByForEach" })
    public static <T> void copyAll(List<T> src, ArrayList<T> dest)
    {
        dest.ensureCapacity(dest.size() + src.size());
        for (int i = 0; i < src.size(); i++)
        {
            dest.add(src.get(i));
        }
    }

    public static TagKey<Block> blockTag(String name)
    {
        return blockTag(FramedConstants.MOD_ID, name);
    }

    public static TagKey<Block> blockTag(String modid, String name)
    {
        return TagKey.create(Registries.BLOCK, new ResourceLocation(modid, name));
    }

    public static TagKey<Item> itemTag(String name)
    {
        return itemTag(FramedConstants.MOD_ID, name);
    }

    public static TagKey<Item> itemTag(String modid, String name)
    {
        return TagKey.create(Registries.ITEM, new ResourceLocation(modid, name));
    }

    public static FluidState readFluidStateFromNbt(CompoundTag tag)
    {
        if (!tag.contains("Name", Tag.TAG_STRING))
        {
            return Fluids.EMPTY.defaultFluidState();
        }

        Fluid fluid = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(tag.getString("Name")));
        Preconditions.checkNotNull(fluid);

        FluidState fluidState = fluid.defaultFluidState();
        if (tag.contains("Properties", Tag.TAG_COMPOUND))
        {
            CompoundTag compoundtag = tag.getCompound("Properties");
            StateDefinition<Fluid, FluidState> statedefinition = fluid.getStateDefinition();

            for(String s : compoundtag.getAllKeys())
            {
                Property<?> property = statedefinition.getProperty(s);
                if (property != null)
                {
                    fluidState = NbtUtils.setValueHelper(fluidState, property, s, compoundtag, tag);
                }
            }
        }

        return fluidState;
    }

    public static Property<?> getRotatableProperty(BlockState state)
    {
        for (Property<?> prop : state.getProperties())
        {
            if (prop.getValueClass() == Direction.Axis.class)
            {
                return prop;
            }
            else if (prop instanceof DirectionProperty)
            {
                return prop;
            }
        }
        return null;
    }

    public static <T extends Comparable<T>> T tryGetValue(BlockState state, Property<T> property, T _default)
    {
        return state.hasProperty(property) ? state.getValue(property) : _default;
    }

    public static void forAllDirections(Consumer<Direction> consumer)
    {
        forAllDirections(true, consumer);
    }

    public static void forAllDirections(boolean includeNull, Consumer<Direction> consumer)
    {
        if (includeNull)
        {
            consumer.accept(null);
        }
        for (Direction dir : DIRECTIONS)
        {
            consumer.accept(dir);
        }
    }

    public static int maskNullDirection(Direction dir)
    {
        return dir == null ? DIRECTIONS.length : dir.ordinal();
    }

    public static void wrapInStateCopy(
            LevelAccessor level,
            BlockPos pos,
            Player player,
            ItemStack stack,
            boolean writeToCamoTwo,
            boolean consumeItem,
            Runnable action
    )
    {
        CamoContainer camo = EmptyCamoContainer.EMPTY;
        boolean glowing = false;
        boolean intangible = false;
        boolean reinforced = false;

        if (level.getBlockEntity(pos) instanceof FramedBlockEntity be)
        {
            camo = be.getCamo();
            glowing = be.isGlowing();
            intangible = be.isIntangible(null);
            reinforced = be.isReinforced();
        }

        action.run();

        if (consumeItem && !player.isCreative())
        {
            stack.shrink(1);
            player.getInventory().setChanged();
        }

        if (level.getBlockEntity(pos) instanceof FramedBlockEntity be)
        {
            be.setCamo(camo, writeToCamoTwo);
            be.setGlowing(glowing);
            be.setIntangible(intangible);
            be.setReinforced(reinforced);
        }
    }

    public static HolderLookup<Block> getBlockHolderLookup(Level level)
    {
        if (level != null)
        {
            return level.holderLookup(Registries.BLOCK);
        }
        //noinspection deprecation
        return BuiltInRegistries.BLOCK.asLookup();
    }

    public static ResourceLocation rl(String path)
    {
        return new ResourceLocation(FramedConstants.MOD_ID, path);
    }

    /**
     * {@return the numeric id of the given value in the given registry}
     */
    public static <T> int getId(Registry<T> registry, T obj)
    {
        return registry.getId(obj);
    }

    /**
     * {@return the value with the given numeric id in the given registry, or the default value of the registry}
     */
    public static <T> T getValue(Registry<T> registry, int id)
    {
        return registry.byId(id);
    }

    public static <T> int getId(ForgeRegistries.Wrapper<T> registry, T obj)
    {
        return getId(registry.registry(), obj);
    }

    public static <T> T getValue(ForgeRegistries.Wrapper<T> registry, int id)
    {
        return getValue(registry.registry(), id);
    }

    public static String formatItemStack(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return "~~EMPTY~~";
        }

        String result = stack.getCount() + "x " + stack.getItem() + "[";
        CompoundTag tag = stack.getTag();
        if (tag != null)
        {
            result += tag;
        }
        return result + "]";
    }

    public static String formatHitResult(@Nullable HitResult hitResult)
    {
        if (hitResult == null)
        {
            return "~~NULL~~";
        }

        ToStringBuilder result = new ToStringBuilder(hitResult)
                .append("Type", hitResult.getType())
                .append("Location", hitResult.getLocation());
        if (hitResult instanceof BlockHitResult blockHit)
        {
            result.append("Position", blockHit.getBlockPos())
                    .append("Side", blockHit.getDirection())
                    .append("Inside", blockHit.isInside());
        }
        else if (hitResult instanceof EntityHitResult entityHit)
        {
            result.append("Entity", entityHit.getEntity());
        }
        return result.toString();
    }

    @ApiStatus.Internal
    public static <T> T loadService(Class<T> clazz)
    {
        // The class loader has to be given explicitly, the context class loader may not see the mod classes on Fabric
        return ServiceLoader.load(clazz, Utils.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
    }



    private Utils() { }
    public static Direction.Axis getPerpendicularAxis(Direction.Axis axisOne, Direction.Axis axisTwo)
    {
        Preconditions.checkArgument(axisOne != axisTwo, "Provided axis must be perpendicular");
        int idx = Lookups.makePerpAxisIndex(axisOne, axisTwo);
        return Objects.requireNonNull(Lookups.PERP_AXIS[idx]);
    }

    public static boolean isHandContext(ItemDisplayContext ctx)
    {
        return ctx.firstPerson() || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }
}
