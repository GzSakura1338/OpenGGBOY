package me.ggboy.mixins.accessors;

import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ClientPlayerEntity.class)
public interface ClientPlayerEntityAccessor {
   @Accessor("ticksSinceLastPositionPacketSent")
   void setTicksSinceLastPositionPacketSent(int i);

   @Accessor("lastYaw")
   float getLastYaw();

   @Accessor("lastYaw")
   void setLastYaw(float f);

   @Accessor("lastPitch")
   float getLastPitch();

   @Accessor("lastPitch")
   void setLastPitch(float f);
}
