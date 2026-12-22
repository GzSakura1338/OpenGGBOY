package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.entity.LivingEntity;
public class EntityJumpEvent extends Event {
   public LivingEntity entity;

   public EntityJumpEvent(LivingEntity entity) {
      this.entity = entity;
   }
}
