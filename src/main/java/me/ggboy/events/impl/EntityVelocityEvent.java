package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.entity.Entity;
public class EntityVelocityEvent extends Event {
   private static final EntityVelocityEvent entityVelocityEvent = new EntityVelocityEvent();
   private Entity entity;
   private double x;
   private double y;
   private double z;
   private boolean explosion;

   public static EntityVelocityEvent create(Entity entity, double d, double d2, double d3, boolean flag) {
      entityVelocityEvent.entity = entity;
      entityVelocityEvent.x = d;
      entityVelocityEvent.y = d2;
      entityVelocityEvent.z = d3;
      entityVelocityEvent.explosion = flag;
      boolean flag2 = false;
      entityVelocityEvent.setCancelled(flag2);
      return entityVelocityEvent;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public double getX() {
      return this.x;
   }

   public void setEntity(Entity entity) {
      this.entity = entity;
   }

   public void setY(double d) {
      this.y = d;
   }

   public double getY() {
      return this.y;
   }

   public void setX(double d) {
      this.x = d;
   }

   private EntityVelocityEvent() {
   }

   public boolean isExplosion() {
      return this.explosion;
   }

   public void setZ(double d) {
      this.z = d;
   }

   public double getZ() {
      return this.z;
   }
}
