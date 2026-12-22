package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
public class PlayerMoveEvent extends Event {
   private final MovementType movementType;
   private Vec3d movement;

   @Generated
   public PlayerMoveEvent(MovementType movementType, Vec3d vec) {
      this.movementType = movementType;
      this.movement = vec;
   }

   @Generated
   public void setMovement(Vec3d vec) {
      this.movement = vec;
   }

   public double getZ() {
      return this.movement.getZ();
   }

   public void setY(double d) {
      this.movement = new Vec3d(this.movement.getX(), d, this.movement.getZ());
   }

   public double getX() {
      return this.movement.getX();
   }

   public void setX(double d) {
      this.movement = new Vec3d(d, this.movement.getY(), this.movement.getZ());
   }

   public void setZ(double d) {
      this.movement = new Vec3d(this.movement.getX(), this.movement.getY(), d);
   }

   @Generated
   public MovementType getMovementType() {
      return this.movementType;
   }

   public double getY() {
      return this.movement.getY();
   }

   @Generated
   public Vec3d getMovement() {
      return this.movement;
   }
}
