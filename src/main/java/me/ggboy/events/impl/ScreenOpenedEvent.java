package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.client.gui.screen.Screen;
public class ScreenOpenedEvent extends Event {
   private static final ScreenOpenedEvent screenOpenedEvent = new ScreenOpenedEvent();
   public Screen screen;

   public static ScreenOpenedEvent create(Screen screen) {
      screenOpenedEvent.setCancelled(false);
      screenOpenedEvent.screen = screen;
      return screenOpenedEvent;
   }
}
