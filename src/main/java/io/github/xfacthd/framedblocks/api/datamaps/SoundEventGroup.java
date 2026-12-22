package io.github.xfacthd.framedblocks.api.datamaps;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.xfacthd.framedblocks.api.util.sound.SoundEventType;
import io.github.xfacthd.framedblocks.platform.datamap.DataMapAccess;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import org.jspecify.annotations.Nullable;

public record SoundEventGroup(SoundEventType type, String group)
{
    public static final Codec<SoundEventGroup> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SoundEventType.CODEC.fieldOf("type").forGetter(SoundEventGroup::type),
            Codec.STRING.fieldOf("group").forGetter(SoundEventGroup::group)
    ).apply(inst, SoundEventGroup::new));

    @Nullable
    public static SoundEventGroup getGroup(@Nullable Holder<SoundEvent> event)
    {
        if (event == null)
        {
            return null;
        }
        return DataMapAccess.getData(event, FramedDataMaps.INSTANCE.soundEventGroups());
    }
}
