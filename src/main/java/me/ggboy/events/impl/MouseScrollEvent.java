package me.ggboy.events.impl;

import me.ggboy.events.Event;
public class MouseScrollEvent extends Event {
   private static final MouseScrollEvent mouseScrollEvent = new MouseScrollEvent();
   public double vertical;

   public static MouseScrollEvent create(double d) {
      mouseScrollEvent.setCancelled(false);
      mouseScrollEvent.vertical = d;
      return mouseScrollEvent;
   }
}
