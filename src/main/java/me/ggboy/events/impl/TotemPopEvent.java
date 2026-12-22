package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.entity.player.PlayerEntity;
public class TotemPopEvent extends Event {
   private final PlayerEntity player;
   private final int count;

   @Generated
   public PlayerEntity getPlayer() {
      return this.player;
   }

   @Generated
   public int getCount() {
      return this.count;
   }

   @Generated
   public TotemPopEvent(PlayerEntity player, int i) {
      this.player = player;
      this.count = i;
   }
}
