package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class SetYawEvent extends Event {
   private final float yaw;

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public SetYawEvent(float f) {
      this.yaw = f;
   }
}
