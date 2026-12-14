package xfacthd.framedblocks.mixin.client.render;

import net.minecraft.client.resources.model.ModelBakery;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.resources.model.ModelBakery$ModelBakerImpl")
public interface AccessorModelBakerImpl
{
    // Synthetic outer class reference, it has no Mojang name
    @Accessor("field_40571")
    ModelBakery framedblocks$getBakery();
}
