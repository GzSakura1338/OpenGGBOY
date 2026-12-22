package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.client.gui.screen.Screen;
public class OpenScreenEvent extends Event {
   private static final OpenScreenEvent openScreenEvent = new OpenScreenEvent();
   public Screen screen;

   public static OpenScreenEvent create(Screen screen) {
      openScreenEvent.setCancelled(false);
      openScreenEvent.screen = screen;
      return openScreenEvent;
   }
}
