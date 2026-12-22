package me.ggboy.mixins.accessors;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(PlayerMoveC2SPacket.class)
public interface MutablePlayerMoveC2SPacketAccessor {
   @Mutable
   @Accessor("onGround")
   void setOnGround(boolean flag);

   @Mutable
   @Accessor("pitch")
   void setPitch(float f);

   @Mutable
   @Accessor("yaw")
   void setYaw(float f);

   @Mutable
   @Accessor("x")
   void setX(double d);

   @Mutable
   @Accessor("z")
   void setZ(double d);

   @Mutable
   @Accessor("y")
   void setY(double d);
}
