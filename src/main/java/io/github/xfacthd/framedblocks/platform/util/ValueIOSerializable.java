package io.github.xfacthd.framedblocks.platform.util;


/**
 * Stand-in for NeoForge's {@code ValueIOSerializable}: objects which can write their state to a {@link CompoundTag} and read it back
 */
public interface ValueIOSerializable
{
    CompoundTag serializeNBT(HolderLookup.Provider provider);

    void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag);
}
