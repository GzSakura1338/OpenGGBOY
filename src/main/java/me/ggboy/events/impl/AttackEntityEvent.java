package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
public class AttackEntityEvent extends Event {
   private final PlayerEntity player;
   private final Entity entity;

   @Generated
   public PlayerEntity getPlayer() {
      return this.player;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }

   @Generated
   public AttackEntityEvent(PlayerEntity player, Entity entity) {
      this.player = player;
      this.entity = entity;
   }
}
