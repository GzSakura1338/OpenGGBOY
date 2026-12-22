package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class SetPitchEvent extends Event {
   private final float pitch;

   @Generated
   public SetPitchEvent(float f) {
      this.pitch = f;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }
}
