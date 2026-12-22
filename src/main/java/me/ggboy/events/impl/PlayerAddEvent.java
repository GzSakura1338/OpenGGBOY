package me.ggboy.events.impl;

import java.util.UUID;
import lombok.Generated;
import me.ggboy.events.Event;
public class PlayerAddEvent extends Event {
   private final UUID uuid;

   @Generated
   public UUID getUuid() {
      return this.uuid;
   }

   @Generated
   public PlayerAddEvent(UUID uUID) {
      this.uuid = uUID;
   }
}
