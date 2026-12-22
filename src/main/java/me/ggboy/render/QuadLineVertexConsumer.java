package me.ggboy.render;

import java.util.List;
import net.minecraft.client.render.VertexConsumer;
public class QuadLineVertexConsumer implements VertexConsumer {
   public static final QuadLineVertexConsumer quadLineVertexConsumer = new QuadLineVertexConsumer();
   private final float[] xCoords = new float[4];
   private final float[] yCoords = new float[4];
   private final float[] zCoords = new float[4];
   private int vertexIndex = 0;

   @Override
   public VertexConsumer vertex(float f, float f2, float f3) {
      this.xCoords[this.vertexIndex] = f;
      this.yCoords[this.vertexIndex] = f2;
      this.zCoords[this.vertexIndex] = f3;
      this.vertexIndex++;
      if (this.vertexIndex == 4) {
         List list = EntityModelRenderer.renderStyle.shine() ? RenderUtils.depthFillQuads : RenderUtils.list;
         List lineSegments = EntityModelRenderer.renderStyle.shine() ? RenderUtils.depthLineSegments : RenderUtils.lineSegments;
         if (EntityModelRenderer.renderStyle.fill()) {
            list.add(
               new RenderLine(
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.getX() + this.xCoords[0] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.getY() + this.yCoords[0] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.getZ() + this.zCoords[0] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.fillColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.getX() + this.xCoords[1] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.getY() + this.yCoords[1] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.getZ() + this.zCoords[1] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.fillColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.getX() + this.xCoords[2] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.getY() + this.yCoords[2] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.getZ() + this.zCoords[2] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.fillColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.getX() + this.xCoords[3] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.getY() + this.yCoords[3] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.getZ() + this.zCoords[3] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.fillColor().getRGB()
                  )
               )
            );
         }

         if (EntityModelRenderer.renderStyle.outline()) {
            lineSegments.add(
               new RenderLine(
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.x + this.xCoords[0] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.y + this.yCoords[0] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.z + this.zCoords[0] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.outlineColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.x + this.xCoords[1] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.y + this.yCoords[1] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.z + this.zCoords[1] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.outlineColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.x + this.xCoords[1] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.y + this.yCoords[1] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.z + this.zCoords[1] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.outlineColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.x + this.xCoords[2] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.y + this.yCoords[2] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.z + this.zCoords[2] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.outlineColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.x + this.xCoords[2] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.y + this.yCoords[2] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.z + this.zCoords[2] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.outlineColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.x + this.xCoords[3] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.y + this.yCoords[3] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.z + this.zCoords[3] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.outlineColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.x + this.xCoords[0] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.y + this.yCoords[0] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.z + this.zCoords[0] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.outlineColor().getRGB()
                  ),
                  new RenderVertex(
                     EntityModelRenderer.matrix,
                     (float)(EntityModelRenderer.vec.x + this.xCoords[0] - EntityModelRenderer.cameraPos.getX()),
                     (float)(EntityModelRenderer.vec.y + this.yCoords[0] - EntityModelRenderer.cameraPos.getY()),
                     (float)(EntityModelRenderer.vec.z + this.zCoords[0] - EntityModelRenderer.cameraPos.getZ()),
                     EntityModelRenderer.renderStyle.outlineColor().getRGB()
                  )
               )
            );
         }

         this.vertexIndex = 0;
      }

      return this;
   }

   @Override
   public VertexConsumer overlay(int i, int i2) {
      return this;
   }

   @Override
   public VertexConsumer color(int i, int i2, int i3, int i4) {
      return this;
   }

   @Override
   public VertexConsumer normal(float f, float f2, float f3) {
      return this;
   }

   @Override
   public VertexConsumer light(int i, int i2) {
      return this;
   }

   @Override
   public VertexConsumer texture(float f, float f2) {
      return this;
   }

   private QuadLineVertexConsumer() {
   }
}
