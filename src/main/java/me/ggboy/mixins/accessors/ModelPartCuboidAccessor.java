package me.ggboy.mixins.accessors;

import net.minecraft.client.model.ModelPart.Cuboid;
import net.minecraft.client.model.ModelPart.Quad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(Cuboid.class)
public interface ModelPartCuboidAccessor {
   @Accessor("sides")
   Quad[] getSides();
}
