package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.Entity;
public class RenderEntityEvent extends Event {
   private final Entity entity;
   private VertexConsumerProvider vertexConsumers;

   @Generated
   public RenderEntityEvent(Entity entity, VertexConsumerProvider vertexConsumers) {
      this.entity = entity;
      this.vertexConsumers = vertexConsumers;
   }

   @Generated
   public VertexConsumerProvider getVertexConsumers() {
      return this.vertexConsumers;
   }

   @Generated
   public void setVertexConsumers(VertexConsumerProvider vertexConsumers) {
      this.vertexConsumers = vertexConsumers;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }
}
