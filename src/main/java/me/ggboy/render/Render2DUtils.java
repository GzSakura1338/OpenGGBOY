package me.ggboy.render;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import me.ggboy.api.MinecraftAccess;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
public class Render2DUtils implements MinecraftAccess {
   public static final Matrix4f matrix = new Matrix4f();
   public static final Matrix4f modelViewMatrix = new Matrix4f();
   public static final Matrix4f positionMatrix = new Matrix4f();

   public static void fillRect(MatrixStack matrices, float f, float f2, float f3, float f4, Color color) {
      Matrix4f positionMatrix2 = matrices.peek().getPositionMatrix();
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      bufferBuilder.vertex(positionMatrix2, f, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2, 0.0F).color(color.getRGB());
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static void fillGradientRect(MatrixStack matrices, float f, float f2, float f3, float f4, Color color, Color color2) {
      Matrix4f positionMatrix2 = matrices.peek().getPositionMatrix();
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      bufferBuilder.vertex(positionMatrix2, f + 1.5F, f2 + 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f + 1.5F, f4 - 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 1.5F, f4 - 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 1.5F, f2 + 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f2, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f + 1.5F, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f + 1.5F, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 1.5F, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 1.5F, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4 - 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4 - 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f2, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f2 + 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2 + 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f2, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f2 + 1.5F, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f + 1.5F, f2 + 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f + 1.5F, f2, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 1.5F, f2, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 1.5F, f2 + 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2 + 1.5F, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4 - 1.5F, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f + 1.5F, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f + 1.5F, f4 - 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 1.5F, f4 - 1.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 1.5F, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4 - 1.5F, 0.0F).color(color2.getRGB());
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static void drawTriangle(MatrixStack matrices, float f, float f2, float f3, float f4, Color color) {
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f, f2, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f - f3, f2 + f4, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f, f2 + f4, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f + f3, f2 + f4, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f, f2, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static void drawVerticalLine(MatrixStack matrices, float f, float f2, float f3, float f4, Color color) {
      Matrix4f positionMatrix2 = matrices.peek().getPositionMatrix();
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      bufferBuilder.vertex(positionMatrix2, f, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f + 0.5F, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f + 0.5F, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 0.5F, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3 - 0.5F, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4 - 0.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4 - 0.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f2 + 0.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2 + 0.5F, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2, 0.0F).color(color.getRGB());
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static void drawCircle(MatrixStack matrices, float f, float f2, float f3, Color color) {
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
      int i = 0;

      do {
         bufferBuilder.vertex(
               matrices.peek().getPositionMatrix(),
               (float)(f + Math.sin(i * 3.141526 / 180.0) * f3),
               (float)(f2 + Math.cos(i * 3.141526 / 180.0) * f3),
               0.0F
            )
            .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      } while (++i <= 360);

      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static void drawHorizontalGradient(MatrixStack matrices, float f, float f2, float f3, float f4, Color color, Color color2) {
      Matrix4f positionMatrix2 = matrices.peek().getPositionMatrix();
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      bufferBuilder.vertex(positionMatrix2, f, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2, 0.0F).color(color2.getRGB());
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static Vec3d worldToScreen(Vec3d vec) {
      Vec3d pos = mc.getEntityRenderDispatcher().camera.getPos();
      int[] ints = new int[4];
      GL11.glGetIntegerv(2978, ints);
      Vector3f vector3f = new Vector3f();
      Vector4f vector4f = new Vector4f((float)(vec.x - pos.x), (float)(vec.y - pos.y), (float)(vec.z - pos.z), 1.0F).mul(positionMatrix);
      Matrix4f matrix2 = new Matrix4f(matrix);
      Matrix4f matrix3 = new Matrix4f(modelViewMatrix);
      matrix2.mul(matrix3).project(vector4f.x(), vector4f.y(), vector4f.z(), ints, vector3f);
      return new Vec3d(
         vector3f.x / mc.getWindow().getScaleFactor(), (mc.getWindow().getHeight() - vector3f.y) / mc.getWindow().getScaleFactor(), vector3f.z
      );
   }

   public static void drawTriangleOutline(MatrixStack matrices, float f, float f2, float f3, float f4, Color color) {
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f, f2, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f - f3, f2 + f4, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f, f2 + f4, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f + f3, f2 + f4, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f, f2, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      GL11.glEnable(2848);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      GL11.glDisable(2848);
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static void drawLine(MatrixStack matrices, float f, float f2, float f3, float f4, Color color) {
      Matrix4f positionMatrix2 = matrices.peek().getPositionMatrix();
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
      bufferBuilder.vertex(positionMatrix2, f, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4, 0.0F).color(color.getRGB());
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      GL11.glHint(3154, 4354);
      GL11.glEnable(2848);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      GL11.glDisable(2848);
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static void drawVerticalGradient(MatrixStack matrices, float f, float f2, float f3, float f4, Color color, Color color2) {
      Matrix4f positionMatrix2 = matrices.peek().getPositionMatrix();
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      bufferBuilder.vertex(positionMatrix2, f, f2, 0.0F).color(color.getRGB());
      bufferBuilder.vertex(positionMatrix2, f, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f4, 0.0F).color(color2.getRGB());
      bufferBuilder.vertex(positionMatrix2, f3, f2, 0.0F).color(color.getRGB());
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static void drawTexturedQuad(MatrixStack matrices, float f, float f2, float f3, float f4, Identifier id, Color color) {
      BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f, f2, 0.0F).texture(0.0F, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f, f4, 0.0F).texture(0.0F, 1.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f3, f4, 0.0F).texture(1.0F, 1.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      bufferBuilder.vertex(matrices.peek().getPositionMatrix(), f3, f2, 0.0F).texture(1.0F, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      RenderSystem.setShaderTexture(0, id);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      RenderSystem.disableDepthTest();
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }
}
