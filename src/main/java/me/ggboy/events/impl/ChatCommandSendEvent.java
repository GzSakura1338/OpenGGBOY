package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class ChatCommandSendEvent extends Event {
   private final String message;

   @Generated
   public String getMessage() {
      return this.message;
   }

   @Generated
   public ChatCommandSendEvent(String s) {
      this.message = s;
   }
}
