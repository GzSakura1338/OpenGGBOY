package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.entity.Entity;
public class EntityRemoveEvent extends Event {
   private Entity entity;

   @Generated
   @Override
   public int hashCode() {
      int i = super.hashCode();
      Entity entity = this.getEntity();
      return i * 59 + (entity == null ? 43 : entity.hashCode());
   }

   @Generated
   @Override
   protected boolean canEqual(Object obj) {
      return obj instanceof EntityRemoveEvent;
   }

   @Generated
   public void setEntity(Entity entity) {
      this.entity = entity;
   }

   @Generated
   @Override
   public String toString() {
      return "EntityRemoveEvent(entity=" + this.getEntity() + ")";
   }

   @Generated
   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (!(obj instanceof EntityRemoveEvent event)) {
         return false;
      } else if (!event.canEqual(this)) {
         return false;
      } else if (!super.equals(obj)) {
         return false;
      } else {
         Entity entity = this.getEntity();
         Entity entity2 = event.getEntity();
         return entity == null ? entity2 == null : entity.equals(entity2);
      }
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }

   public EntityRemoveEvent(Entity entity) {
      this.entity = entity;
   }
}
