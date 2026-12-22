package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class MousePressEvent extends Event {
   private final int button;

   @Generated
   public int getButton() {
      return this.button;
   }

   @Generated
   public MousePressEvent(int i) {
      this.button = i;
   }
}
