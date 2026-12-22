package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class MouseButtonEvent extends Event {
   private static final MouseButtonEvent mouseButtonEvent = new MouseButtonEvent();
   public int button;
   public int action;
   public int mods;

   @Generated
   public int getMods() {
      return this.mods;
   }

   public static MouseButtonEvent create(int i, int i2, int i3) {
      mouseButtonEvent.button = i;
      mouseButtonEvent.action = i2;
      mouseButtonEvent.mods = i3;
      mouseButtonEvent.setCancelled(false);
      return mouseButtonEvent;
   }

   @Generated
   public int getButton() {
      return this.button;
   }

   @Generated
   public int getAction() {
      return this.action;
   }
}
