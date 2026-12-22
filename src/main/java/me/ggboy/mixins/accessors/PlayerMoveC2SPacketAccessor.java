package me.ggboy.mixins.accessors;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(PlayerMoveC2SPacket.class)
public interface PlayerMoveC2SPacketAccessor {
   @Accessor("yaw")
   @Mutable
   void setYaw(float f);

   @Accessor("pitch")
   @Mutable
   void setPitch(float f);

   @Accessor("onGround")
   @Mutable
   void setOnGround(boolean flag);

   @Accessor("changeLook")
   @Mutable
   void setChangeLook(boolean flag);

   @Accessor("y")
   @Mutable
   void hookSetY(double d);
}
