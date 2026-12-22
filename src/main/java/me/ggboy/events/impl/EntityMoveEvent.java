package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
public class EntityMoveEvent extends Event {
   private static final EntityMoveEvent entityMoveEvent = new EntityMoveEvent();
   public MovementType movementType;
   public Vec3d movement;

   public static EntityMoveEvent create(MovementType movementType, Vec3d vec) {
      entityMoveEvent.movementType = movementType;
      entityMoveEvent.movement = vec;
      return entityMoveEvent;
   }
}
