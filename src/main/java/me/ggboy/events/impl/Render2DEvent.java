package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
public class Render2DEvent extends Event {
   private final DrawContext context;
   private final float tickDelta;

   @Generated
   public DrawContext getContext() {
      return this.context;
   }

   @Generated
   public float getTickDelta() {
      return this.tickDelta;
   }

   public MatrixStack getMatrices() {
      return this.context.getMatrices();
   }

   @Generated
   public Render2DEvent(DrawContext context, float f) {
      this.context = context;
      this.tickDelta = f;
   }
}
