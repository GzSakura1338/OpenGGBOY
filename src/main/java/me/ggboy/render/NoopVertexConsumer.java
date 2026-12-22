package me.ggboy.render;

import net.minecraft.client.render.VertexConsumer;
public class NoopVertexConsumer implements VertexConsumer {
   public static final NoopVertexConsumer noopVertexConsumer = new NoopVertexConsumer();

   @Override
   public VertexConsumer color(int i, int i2, int i3, int i4) {
      return this;
   }

   @Override
   public VertexConsumer light(int i, int i2) {
      return this;
   }

   @Override
   public VertexConsumer normal(float f, float f2, float f3) {
      return this;
   }

   @Override
   public VertexConsumer overlay(int i, int i2) {
      return this;
   }

   @Override
   public VertexConsumer texture(float f, float f2) {
      return this;
   }

   @Override
   public VertexConsumer vertex(float f, float f2, float f3) {
      return this;
   }

   private NoopVertexConsumer() {
   }
}
