package me.ggboy.events.impl;

import me.ggboy.events.Event;
public class BooleanFlagEvent extends Event {
   private boolean flagValue = false;
   private static final BooleanFlagEvent booleanFlagEvent = new BooleanFlagEvent();

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public static BooleanFlagEvent create(boolean flag) {
      booleanFlagEvent.flagValue = flag;
      return booleanFlagEvent;
   }
}
