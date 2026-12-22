package me.ggboy.managers;

import lombok.Generated;
import me.ggboy.modules.Module;
public class RotationRequest {
   private float yaw;
   private float pitch;
   private final Module module;
   private final int priority;
   private long timestamp;

   @Generated
   public void setTimestamp(long l) {
      this.timestamp = l;
   }

   @Generated
   public Module getModule() {
      return this.module;
   }

   @Generated
   public int getPriority() {
      return this.priority;
   }

   @Generated
   public void setPitch(float f) {
      this.pitch = f;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   public RotationRequest(float f, float f2, Module module, int i) {
      this.yaw = f;
      this.pitch = f2;
      this.module = module;
      this.priority = i;
      this.timestamp = System.currentTimeMillis();
   }

   @Generated
   public void setYaw(float f) {
      this.yaw = f;
   }

   @Generated
   public long getTimestamp() {
      return this.timestamp;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   public RotationRequest(float f, float f2, int i) {
      this.yaw = f;
      this.pitch = f2;
      this.module = null;
      this.priority = i;
      this.timestamp = System.currentTimeMillis();
   }
}
