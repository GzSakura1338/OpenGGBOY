package me.ggboy.events.impl;

import me.ggboy.events.Event;
public class PlayerRotationEvent extends Event {
   public static final PlayerRotationEvent playerRotationEvent = new PlayerRotationEvent();
   private float yaw;
   private float pitch;
   private boolean changed = false;

   private PlayerRotationEvent() {
   }

   public float getYaw() {
      return this.yaw;
   }

   public static PlayerRotationEvent create(float f, float f2) {
      playerRotationEvent.yaw = f;
      playerRotationEvent.pitch = f2;
      return playerRotationEvent;
   }

   public void setPitch(float f) {
      this.pitch = f;
      this.changed = true;
   }

   public void setYaw(float f) {
      this.yaw = f;
      this.changed = true;
   }

   public float getPitch() {
      return this.pitch;
   }

   public boolean isChanged() {
      return this.changed;
   }
}
