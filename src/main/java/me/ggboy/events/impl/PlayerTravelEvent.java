package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.util.math.Vec3d;
public class PlayerTravelEvent extends Event {
   private final Vec3d vec;

   @Generated
   public Vec3d getVec() {
      return this.vec;
   }

   @Generated
   public PlayerTravelEvent(Vec3d vec) {
      this.vec = vec;
   }
}
