package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class MouseReleaseEvent extends Event {
   private final int button;

   @Generated
   public MouseReleaseEvent(int i) {
      this.button = i;
   }

   @Generated
   public int getButton() {
      return this.button;
   }
}
