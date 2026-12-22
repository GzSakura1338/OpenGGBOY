package me.ggboy.mixins.accessors;

import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(Mouse.class)
public interface MouseAccessor {
   @Invoker("onMouseButton")
   void invokeOnMouseButton(long l, int i, int i2, int i3);
}
