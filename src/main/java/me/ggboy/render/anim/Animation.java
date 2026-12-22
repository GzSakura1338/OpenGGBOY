package me.ggboy.render.anim;

import lombok.Generated;
import net.minecraft.util.math.MathHelper;
public class Animation {
   private float targetValue;
   private float startValue;
   private long startTimeMs;
   private Easing easing;
   private final int durationMs;

   public Animation(float f, float f2, int i, Easing easing) {
      this.startValue = f;
      this.targetValue = f2;
      this.durationMs = i;
      this.easing = easing;
      this.startTimeMs = System.currentTimeMillis();
   }

   @Generated
   public long getStartTimeMs() {
      return this.startTimeMs;
   }

   @Generated
   public void setStartTimeMs(long l) {
      this.startTimeMs = l;
   }

   @Generated
   public float getStartValue() {
      return this.startValue;
   }

   public float getCurrentValue() {
      return MathHelper.lerp(AnimationUtils.ease(AnimationUtils.getProgress(this.startTimeMs, this.durationMs), this.easing), this.startValue, this.targetValue);
   }

   public float animateTo(float f) {
      float f2 = MathHelper.lerp(AnimationUtils.ease(AnimationUtils.getProgress(this.startTimeMs, this.durationMs), this.easing), this.startValue, this.targetValue);
      if (this.targetValue != f) {
         this.startValue = f2;
         this.targetValue = f;
         this.startTimeMs = System.currentTimeMillis();
      }

      return f2;
   }

   @Generated
   public int getDurationMs() {
      return this.durationMs;
   }

   @Generated
   public void setEasing(Easing easing) {
      this.easing = easing;
   }

   public Animation(int i, Easing easing) {
      this.startValue = 0.0F;
      this.targetValue = 0.0F;
      this.durationMs = i;
      this.easing = easing;
      this.startTimeMs = System.currentTimeMillis();
   }

   @Generated
   public void setTargetValue(float f) {
      this.targetValue = f;
   }

   @Generated
   public void setStartValue(float f) {
      this.startValue = f;
   }

   @Generated
   public Easing getEasing() {
      return this.easing;
   }

   @Generated
   public float getTargetValue() {
      return this.targetValue;
   }
}
