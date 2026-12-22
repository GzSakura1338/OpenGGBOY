package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.util.math.Vec3d;
public class UpdateVelocityEvent extends Event {
   private final Vec3d movementInput;
   private final float speed;
   private Vec3d vec;

   @Generated
   public void setVec(Vec3d vec) {
      this.vec = vec;
   }

   @Generated
   public Vec3d getMovementInput() {
      return this.movementInput;
   }

   @Generated
   public UpdateVelocityEvent(Vec3d vec, float f) {
      this.movementInput = vec;
      this.speed = f;
   }

   @Generated
   public float getSpeed() {
      return this.speed;
   }

   @Generated
   public Vec3d getVec() {
      return this.vec;
   }
}
