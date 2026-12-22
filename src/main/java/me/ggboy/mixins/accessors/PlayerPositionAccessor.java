package me.ggboy.mixins.accessors;

import net.minecraft.entity.player.PlayerPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(PlayerPosition.class)
public interface PlayerPositionAccessor {
   @Accessor("yaw")
   @Mutable
   void setYaw(float f);

   @Accessor("pitch")
   @Mutable
   void setPitch(float f);
}
