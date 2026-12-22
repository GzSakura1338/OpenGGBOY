package me.ggboy.events.impl;

import me.ggboy.events.Event;
public class TimerEvent extends Event {
   private float multiplier = 1.0F;
   private boolean modified;

   public float getMultiplier() {
      return this.multiplier;
   }

   public void setMultiplier(float f) {
      this.modified = true;
      this.multiplier = f;
   }

   public boolean isModified() {
      return this.modified;
   }
}
