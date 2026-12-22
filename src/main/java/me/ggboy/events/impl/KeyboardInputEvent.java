package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class KeyboardInputEvent extends Event {
   private float forward;
   private float sideways;

   @Generated
   public float getForward() {
      return this.forward;
   }

   @Generated
   public float getSideways() {
      return this.sideways;
   }

   @Generated
   public KeyboardInputEvent(float f, float f2) {
      this.forward = f;
      this.sideways = f2;
   }

   @Generated
   public void setSideways(float f) {
      this.sideways = f;
   }

   @Generated
   public void setForward(float f) {
      this.forward = f;
   }
}
