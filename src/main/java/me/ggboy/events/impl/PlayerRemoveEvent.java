package me.ggboy.events.impl;

import java.util.UUID;
import lombok.Generated;
import me.ggboy.events.Event;
public class PlayerRemoveEvent extends Event {
   private final UUID uuid;

   @Generated
   public PlayerRemoveEvent(UUID uUID) {
      this.uuid = uUID;
   }

   @Generated
   public UUID getUuid() {
      return this.uuid;
   }
}
