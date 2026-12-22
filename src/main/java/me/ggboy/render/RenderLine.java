package me.ggboy.render;

import net.minecraft.client.render.BufferBuilder;
public record RenderLine(RenderVertex... vertices) {
   public void emitVertices(BufferBuilder bufferBuilder) {
      for (RenderVertex renderVertex : this.vertices) {
         bufferBuilder.vertex(renderVertex.matrix(), renderVertex.x(), renderVertex.y(), renderVertex.z()).color(renderVertex.color());
      }
   }
}
