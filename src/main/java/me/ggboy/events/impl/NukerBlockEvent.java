package me.ggboy.events.impl;

import me.ggboy.events.Event;
public class NukerBlockEvent extends Event {
   private static final NukerBlockEvent nukerBlockEvent = new NukerBlockEvent();
   public int blockId;

   public static NukerBlockEvent create(int i) {
      nukerBlockEvent.blockId = i;
      return nukerBlockEvent;
   }
}
