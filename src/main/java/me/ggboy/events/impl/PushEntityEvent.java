package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.entity.Entity;
public class PushEntityEvent extends Event {
   private final Entity entity;
   private final Entity targetEntity;

   public Entity getTargetEntity() {
      return this.targetEntity;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public PushEntityEvent(Entity entity, Entity entity2) {
      this.entity = entity;
      this.targetEntity = entity2;
   }
}
