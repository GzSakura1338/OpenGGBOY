package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.entity.player.PlayerEntity;
public class PlayerDeathEvent extends Event {
   private final PlayerEntity player;

   @Generated
   public PlayerDeathEvent(PlayerEntity player) {
      this.player = player;
   }

   @Generated
   public PlayerEntity getPlayer() {
      return this.player;
   }
}
