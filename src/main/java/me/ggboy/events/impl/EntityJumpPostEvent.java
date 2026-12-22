package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.entity.LivingEntity;
public class EntityJumpPostEvent extends Event {
   public LivingEntity entity;

   public EntityJumpPostEvent(LivingEntity entity) {
      this.entity = entity;
   }
}
