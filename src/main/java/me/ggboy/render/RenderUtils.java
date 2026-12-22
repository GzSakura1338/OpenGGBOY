package me.ggboy.render;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.mixins.accessors.WorldRendererAccessor;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
public class RenderUtils implements MinecraftAccess {
   public static boolean shaderReady = false;
   public static List list = new ArrayList();
   public static List lineSegments = new ArrayList();
   public static List depthFillQuads = new ArrayList();
   public static List depthLineSegments = new ArrayList();
   private static final float labelBaseScale = 0.0018F;
   private static final float labelDistDivisor = 10000.0F;
   private static final float labelMaxScale = 0.8F;
   private static final float labelMinScale = 0.01F;

   public static void queueFilledBox(MatrixStack matrices, Box box, Color color) {
      queueFilledBox(matrices, box, color, color);
   }

   public static void queueFilledBox(MatrixStack matrices, Box box, Color color, Color color2) {
      if (shaderReady) {
         if (isInFrustum(box)) {
            Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
            box = toCameraSpace(box);
            list.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB())
               )
            );
            list.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB())
               )
            );
            list.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB())
               )
            );
            list.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB())
               )
            );
            list.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB())
               )
            );
            list.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.maxZ, color2.getRGB())
               )
            );
         }
      }
   }

   public static void drawCircleOutline(MatrixStack matrices, Vec3d vec, double d, RenderPlane renderPlane, Color color, Color color2, int i) {
      if (shaderReady) {
         if (i >= 3) {
            Box box = getPlaneBounds(vec, d, renderPlane);
            if (isInFrustum(box)) {
               Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
               vec = toCameraSpace(vec);
               BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
               bufferBuilder.vertex(positionMatrix, (float)vec.x, (float)vec.y, (float)vec.z).color(color.getRGB());

               for (int i2 = 0; i2 <= i; i2++) {
                  double d2 = (Math.PI * 2) * i2 / i;
                  Vec3d vec2 = getCirclePoint(vec, d, d2, renderPlane);
                  float f = (float)((double)i2 / i);
                  Color color3 = lerpColor(color, color2, f);
                  bufferBuilder.vertex(positionMatrix, (float)vec2.x, (float)vec2.y, (float)vec2.z).color(color3.getRGB());
               }

               RenderSystem.enableBlend();
               RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
               RenderSystem.disableDepthTest();
               RenderSystem.disableCull();
               RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
               BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
               RenderSystem.enableCull();
               RenderSystem.enableDepthTest();
               RenderSystem.disableBlend();
            }
         }
      }
   }

   public static void drawRing(MatrixStack matrices, Vec3d vec, double d, RenderPlane renderPlane, Color color, Color color2, int i) {
      if (shaderReady) {
         if (i >= 3) {
            Box box = getPlaneBounds(vec, d, renderPlane);
            if (isInFrustum(box)) {
               Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
               vec = toCameraSpace(vec);

               for (int i2 = 0; i2 < i; i2++) {
                  double d2 = (Math.PI * 2) * i2 / i;
                  double d3 = (Math.PI * 2) * (i2 + 1) / i;
                  Vec3d vec2 = getCirclePoint(vec, d, d2, renderPlane);
                  Vec3d vec3 = getCirclePoint(vec, d, d3, renderPlane);
                  float f = (float)((double)i2 / i);
                  float f2 = (float)((double)(i2 + 1) / i);
                  Color color3 = lerpColor(color, color2, f);
                  Color color4 = lerpColor(color, color2, f2);
                  lineSegments.add(
                     new RenderLine(
                        new RenderVertex(positionMatrix, (float)vec2.x, (float)vec2.y, (float)vec2.z, color3.getRGB()),
                        new RenderVertex(positionMatrix, (float)vec3.x, (float)vec3.y, (float)vec3.z, color4.getRGB())
                     )
                  );
               }
            }
         }
      }
   }

   public static void drawWorldText(MatrixStack matrices, String s, double d, double d2, double d3, float f, boolean flag, Color color) {
      Immediate entityVertexConsumers = mc.getBufferBuilders().getEntityVertexConsumers();
      Vec3d vec = new Vec3d(
         d - mc.getEntityRenderDispatcher().camera.getPos().x,
         d2 - mc.getEntityRenderDispatcher().camera.getPos().y,
         d3 - mc.getEntityRenderDispatcher().camera.getPos().z
      );
      matrices.push();
      matrices.translate(vec.x, vec.y, vec.z);
      matrices.multiply(mc.getEntityRenderDispatcher().getRotation());
      matrices.scale(f, -f, f);
      if (flag) {
         Render2DUtils.fillRect(
            matrices,
            -GGBoyClient.fontManager.getStringWidth(s) / 2.0F - 2.0F,
            -GGBoyClient.fontManager.getFontHeight() - 2,
            GGBoyClient.fontManager.getStringWidth(s) / 2.0F + 2.0F,
            1.0F,
            new Color(0, 0, 0, 100)
         );
      }

      GGBoyClient.fontManager.drawStringWorld(matrices, s, -GGBoyClient.fontManager.getStringWidth(s) / 2, -GGBoyClient.fontManager.getFontHeight(), entityVertexConsumers, color);
      matrices.pop();
   }

   private static Box toCameraSpace(Box box) {
      Vec3d pos = mc.gameRenderer.getCamera().getPos();
      return new Box(
         box.minX - pos.getX(), box.minY - pos.getY(), box.minZ - pos.getZ(), box.maxX - pos.getX(), box.maxY - pos.getY(), box.maxZ - pos.getZ()
      );
   }

   public static void drawFilledCircle(MatrixStack matrices, Vec3d vec, double d, RenderPlane renderPlane, Color color, int i) {
      drawFilledCircleGradient(matrices, vec, d, renderPlane, color, color, i);
   }

   public static void queueLine(MatrixStack matrices, Vec3d vec, Vec3d vec2, Color color) {
      Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
      vec = toCameraSpace(vec);
      vec2 = toCameraSpace(vec2);
      lineSegments.add(
         new RenderLine(
            new RenderVertex(positionMatrix, (float)vec.x, (float)vec.y, (float)vec.z, color.getRGB()),
            new RenderVertex(positionMatrix, (float)vec2.x, (float)vec2.y, (float)vec2.z, color.getRGB())
         )
      );
   }

   public static boolean isInFrustum(Box box) {
      return ((WorldRendererAccessor)mc.worldRenderer).getFrustum() != null && ((WorldRendererAccessor)mc.worldRenderer).getFrustum().isVisible(box);
   }

   private static Vec3d getCirclePoint(Object obj, double d, double d2, Object obj2) {
      return switch ((RenderPlane)obj2) {
         case XY -> new Vec3d(((Vec3d)obj).x + d * Math.cos(d2), ((Vec3d)obj).y + d * Math.sin(d2), ((Vec3d)obj).z);
         case XZ -> new Vec3d(((Vec3d)obj).x + d * Math.cos(d2), ((Vec3d)obj).y, ((Vec3d)obj).z + d * Math.sin(d2));
         case YZ -> new Vec3d(((Vec3d)obj).x, ((Vec3d)obj).y + d * Math.cos(d2), ((Vec3d)obj).z + d * Math.sin(d2));
      };
   }

   public static void drawFilledCircleGradient(MatrixStack matrices, Vec3d vec, double d, RenderPlane renderPlane, Color color, Color color2, int i) {
      if (shaderReady) {
         if (i >= 3) {
            Box box = getPlaneBounds(vec, d, renderPlane);
            if (isInFrustum(box)) {
               Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
               vec = toCameraSpace(vec);
               double d2 = (Math.PI * 2) * d;
               double d3 = 0.0;

               while (d3 < d2) {
                  double d4 = d3 + 0.15;
                  if (d4 > d2) {
                     d4 = d2;
                  }

                  double d5 = d3 / d2 * 2.0 * Math.PI;
                  double d6 = d4 / d2 * 2.0 * Math.PI;
                  Vec3d vec2 = getCirclePoint(vec, d, d5, renderPlane);
                  Vec3d vec3 = getCirclePoint(vec, d, d6, renderPlane);
                  float f = (float)(d3 / d2);
                  float f2 = (float)(d4 / d2);
                  Color color3 = lerpColor(color, color2, f);
                  Color color4 = lerpColor(color, color2, f2);
                  lineSegments.add(
                     new RenderLine(
                        new RenderVertex(positionMatrix, (float)vec2.x, (float)vec2.y, (float)vec2.z, color3.getRGB()),
                        new RenderVertex(positionMatrix, (float)vec3.x, (float)vec3.y, (float)vec3.z, color4.getRGB())
                     )
                  );
                  d3 = d4 + 0.05;
               }
            }
         }
      }
   }

   public static void drawScaledWorldText(MatrixStack matrices, String s, double d, double d2, double d3, int i, boolean flag, Color color) {
      Vec3d pos = mc.getEntityRenderDispatcher().camera.getPos();
      float f = (float)pos.squaredDistanceTo(d, d2, d3);
      float f2 = (float)Math.sqrt(f);
      float f3 = 0.0018F + i / 10000.0F * f2;
      f3 = Math.max(0.01F, Math.min(f3, 0.8F));
      drawWorldText(matrices, s, d, d2, d3, f3, flag, color);
   }

   public static void flushBatches(List list2, List list3, boolean flag) {
      RenderSystem.enableBlend();
      if (flag) {
         RenderSystem.blendFunc(770, 32772);
      } else {
         RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      }

      RenderSystem.disableDepthTest();
      if (!list2.isEmpty()) {
         BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);

         for (RenderLine renderLine : (Iterable<RenderLine>) (list2)) {
            renderLine.emitVertices(bufferBuilder);
         }

         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         RenderSystem.disableCull();
         BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
         RenderSystem.enableCull();
      }

      if (!list3.isEmpty()) {
         BufferBuilder bufferBuilder2 = RenderSystem.renderThreadTesselator().begin(DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

         for (RenderLine renderLine2 : (Iterable<RenderLine>) (list3)) {
            renderLine2.emitVertices(bufferBuilder2);
         }

         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         GL11.glHint(3154, 4354);
         GL11.glEnable(2848);
         BufferRenderer.drawWithGlobalProgram(bufferBuilder2.end());
         GL11.glDisable(2848);
      }

      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   private static Box getPlaneBounds(Object obj, double d, Object obj2) {
      return switch ((RenderPlane)obj2) {
         case XY -> new Box(((Vec3d)obj).x - d, ((Vec3d)obj).y - d, ((Vec3d)obj).z, ((Vec3d)obj).x + d, ((Vec3d)obj).y + d, ((Vec3d)obj).z);
         case XZ -> new Box(((Vec3d)obj).x - d, ((Vec3d)obj).y, ((Vec3d)obj).z - d, ((Vec3d)obj).x + d, ((Vec3d)obj).y, ((Vec3d)obj).z + d);
         case YZ -> new Box(((Vec3d)obj).x, ((Vec3d)obj).y - d, ((Vec3d)obj).z - d, ((Vec3d)obj).x, ((Vec3d)obj).y + d, ((Vec3d)obj).z + d);
      };
   }

   public static void drawSolidCircleOutline(MatrixStack matrices, Vec3d vec, double d, RenderPlane renderPlane, Color color, int i) {
      drawCircleOutline(matrices, vec, d, renderPlane, color, color, i);
   }

   public static void drawBoxOutline(MatrixStack matrices, Box box, Color color) {
      drawBoxOutline(matrices, box, color, color);
   }

   public static void drawBoxOutline(MatrixStack matrices, Box box, Color color, Color color2) {
      if (shaderReady) {
         if (isInFrustum(box)) {
            Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
            box = toCameraSpace(box);
            drawLine(positionMatrix, box.minX, box.minY, box.minZ, box.maxX, box.minY, box.minZ, color2, color2);
            drawLine(positionMatrix, box.minX, box.minY, box.maxZ, box.maxX, box.minY, box.maxZ, color2, color2);
            drawLine(positionMatrix, box.minX, box.minY, box.minZ, box.minX, box.minY, box.maxZ, color2, color2);
            drawLine(positionMatrix, box.maxX, box.minY, box.minZ, box.maxX, box.minY, box.maxZ, color2, color2);
            drawLine(positionMatrix, box.minX, box.maxY, box.minZ, box.maxX, box.maxY, box.minZ, color, color);
            drawLine(positionMatrix, box.minX, box.maxY, box.maxZ, box.maxX, box.maxY, box.maxZ, color, color);
            drawLine(positionMatrix, box.minX, box.maxY, box.minZ, box.minX, box.maxY, box.maxZ, color, color);
            drawLine(positionMatrix, box.maxX, box.maxY, box.minZ, box.maxX, box.maxY, box.maxZ, color, color);
            drawLine(positionMatrix, box.minX, box.minY, box.minZ, box.minX, box.maxY, box.minZ, color2, color);
            drawLine(positionMatrix, box.maxX, box.minY, box.minZ, box.maxX, box.maxY, box.minZ, color2, color);
            drawLine(positionMatrix, box.minX, box.minY, box.maxZ, box.minX, box.maxY, box.maxZ, color2, color);
            drawLine(positionMatrix, box.maxX, box.minY, box.maxZ, box.maxX, box.maxY, box.maxZ, color2, color);
         }
      }
   }

   public static void drawSolidRing(MatrixStack matrices, Vec3d vec, double d, RenderPlane renderPlane, Color color, int i) {
      drawRing(matrices, vec, d, renderPlane, color, color, i);
   }

   private static void drawLine(Object obj, double d, double d2, double d3, double d4, double d5, double d6, Object obj2, Object obj3) {
      double d7 = d4 - d;
      double d8 = d5 - d2;
      double d9 = d6 - d3;
      double d10 = Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
      if (!(d10 <= 0.0)) {
         double d11 = d7 / d10;
         double d12 = d8 / d10;
         double d13 = d9 / d10;
         double d14 = 0.0;

         while (d14 < d10) {
            double d15 = d14 + 0.15;
            if (d15 > d10) {
               d15 = d10;
            }

            float f = (float)(d + d11 * d14);
            float f2 = (float)(d2 + d12 * d14);
            float f3 = (float)(d3 + d13 * d14);
            float f4 = (float)(d + d11 * d15);
            float f5 = (float)(d2 + d12 * d15);
            float f6 = (float)(d3 + d13 * d15);
            float f7 = (float)(d14 / d10);
            float f8 = (float)(d15 / d10);
            Color color = lerpColor((Color)obj2, (Color)obj3, f7);
            Color color2 = lerpColor((Color)obj2, (Color)obj3, f8);
            lineSegments.add(
               new RenderLine(
                  new RenderVertex((Matrix4f)obj, f, f2, f3, color.getRGB()), new RenderVertex((Matrix4f)obj, f4, f5, f6, color2.getRGB())
               )
            );
            d14 = d15 + 0.05;
         }
      }
   }

   private static Color lerpColor(Object obj, Object obj2, float f) {
      int i = (int)(((Color)obj).getRed() + (((Color)obj2).getRed() - ((Color)obj).getRed()) * f);
      int i2 = (int)(((Color)obj).getGreen() + (((Color)obj2).getGreen() - ((Color)obj).getGreen()) * f);
      int i3 = (int)(((Color)obj).getBlue() + (((Color)obj2).getBlue() - ((Color)obj).getBlue()) * f);
      int i4 = (int)(((Color)obj).getAlpha() + (((Color)obj2).getAlpha() - ((Color)obj).getAlpha()) * f);
      return new Color(i, i2, i3, i4);
   }

   private static Vec3d toCameraSpace(Vec3d vec) {
      Vec3d pos = mc.gameRenderer.getCamera().getPos();
      return new Vec3d(vec.x - pos.getX(), vec.y - pos.getY(), vec.z - pos.getZ());
   }

   public static void queueBoxOutline(MatrixStack matrices, Box box, Color color) {
      queueBoxOutline(matrices, box, color, color);
   }

   public static void resetQueues() {
      list = new ArrayList();
      lineSegments = new ArrayList();
      depthFillQuads = new ArrayList();
      depthLineSegments = new ArrayList();
      shaderReady = true;
   }

   public static void queueBoxOutline(MatrixStack matrices, Box box, Color color, Color color2) {
      if (shaderReady) {
         if (isInFrustum(box)) {
            Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
            box = toCameraSpace(box);
            lineSegments.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.maxZ, color2.getRGB())
               )
            );
            lineSegments.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.minZ, color2.getRGB())
               )
            );
            lineSegments.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB())
               )
            );
            lineSegments.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB())
               )
            );
            lineSegments.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.minZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB())
               )
            );
            lineSegments.add(
               new RenderLine(
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.minY, (float)box.maxZ, color2.getRGB()),
                  new RenderVertex(positionMatrix, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB())
               )
            );
         }
      }
   }
}
