package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.entity.player.PlayerEntity;
public class KillEvent extends Event {
   private final PlayerEntity player;

   @Generated
   public KillEvent(PlayerEntity player) {
      this.player = player;
   }

   @Generated
   public PlayerEntity getPlayer() {
      return this.player;
   }
}
