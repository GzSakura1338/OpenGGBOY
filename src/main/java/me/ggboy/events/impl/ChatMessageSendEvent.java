package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class ChatMessageSendEvent extends Event {
   private String message;

   @Generated
   public String getMessage() {
      return this.message;
   }

   @Generated
   public void setMessage(String s) {
      this.message = s;
   }

   @Generated
   public ChatMessageSendEvent(String s) {
      this.message = s;
   }
}
