package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.client.util.math.MatrixStack;
public class Render3DLateEvent extends Event {
   private final MatrixStack matrices;
   private final float tickDelta;

   @Generated
   public MatrixStack getMatrices() {
      return this.matrices;
   }

   @Generated
   public Render3DLateEvent(MatrixStack matrices, float f) {
      this.matrices = matrices;
      this.tickDelta = f;
   }

   @Generated
   public float getTickDelta() {
      return this.tickDelta;
   }
}
