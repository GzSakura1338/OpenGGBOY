package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.entity.Entity;
public class EntityAddEvent extends Event {
   private final Entity entity;

   @Generated
   public EntityAddEvent(Entity entity) {
      this.entity = entity;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }
}
