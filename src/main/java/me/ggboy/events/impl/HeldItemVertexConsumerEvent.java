package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.client.render.VertexConsumerProvider;
public class HeldItemVertexConsumerEvent extends Event {
   private VertexConsumerProvider vertexConsumers;

   @Generated
   public HeldItemVertexConsumerEvent(VertexConsumerProvider vertexConsumers) {
      this.vertexConsumers = vertexConsumers;
   }

   @Generated
   public void setVertexConsumers(VertexConsumerProvider vertexConsumers) {
      this.vertexConsumers = vertexConsumers;
   }

   @Generated
   public VertexConsumerProvider getVertexConsumers() {
      return this.vertexConsumers;
   }
}
