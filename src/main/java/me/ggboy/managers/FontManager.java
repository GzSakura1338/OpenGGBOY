package me.ggboy.managers;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.mixins.accessors.DrawContextAccessor;
import me.ggboy.mixins.accessors.TextRendererAccessor;
import me.ggboy.modules.core.Font;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.font.CustomFont;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import org.joml.Matrix4f;
public class FontManager implements MinecraftAccess {
   private CustomFont customFont;
   private CustomFont secondaryFont;
   private CustomFont fallbackFont;

   public void drawString(DrawContext context, String s, int i, int i2, Color color) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && this.customFont != null) {
         Class<Font> classValue = Font.class;
         if (!Objects.equals("None".toUpperCase(), ((Font)GGBoyClient.moduleManager.getModule(classValue)).shadowMode.getValue().toUpperCase())) {
            this.customFont.drawString(context.getMatrices(), s, i + this.getShadowOffset(), i2 + this.getShadowOffset(), color.getRGB(), true);
         }

         CustomFont customFont = this.customFont;
         MatrixStack matrices = context.getMatrices();
         float f = i;
         float f2 = i2;
         int i3 = color.getRGB();
         float f3 = f2;
         float f4 = f;
         MatrixStack matrices2 = matrices;
         customFont.drawString(matrices2, s, f4, f3, i3, false);
      } else {
         context.drawText(mc.textRenderer, s, i, i2, color.getRGB(), true);
      }
   }

   @Generated
   public CustomFont getSecondaryFont() {
      return this.secondaryFont;
   }

   public void drawStringWithOutline(DrawContext context, String s, int i, int i2, Color color, Color color2) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && this.customFont != null) {
         this.customFont.drawString(context.getMatrices(), CustomFont.stripColorCodes(s), i + 0.5F, i2 - 0.5F, color2.getRGB(), false);
         this.customFont.drawString(context.getMatrices(), CustomFont.stripColorCodes(s), i - 0.5F, i2 + 0.5F, color2.getRGB(), false);
         this.customFont.drawString(context.getMatrices(), CustomFont.stripColorCodes(s), i + 0.5F, i2 + 0.5F, color2.getRGB(), false);
         this.customFont.drawString(context.getMatrices(), CustomFont.stripColorCodes(s), i - 0.5F, i2 - 0.5F, color2.getRGB(), false);
         this.customFont.drawString(context.getMatrices(), s, i, i2, color.getRGB(), false);
      } else {
         mc.textRenderer
            .drawWithOutline(
               Text.literal(s).asOrderedText(),
               mc.getWindow().getScaledWidth() / 2.0F - GGBoyClient.fontManager.getStringWidth(s) / 2.0F,
               mc.getWindow().getScaledHeight() / 2.0F + 16.0F,
               color.getRGB(),
               color2.getRGB(),
               context.getMatrices().peek().getPositionMatrix(),
               ((DrawContextAccessor)context).getVertexConsumers(),
               0
            );
      }
   }

   public void drawStringWithFont(DrawContext context, String s, int i, int i2, Color color, CustomFont customFont) {
      if (customFont != null) {
         customFont.drawString(context.getMatrices(), s, i, i2, color.getRGB(), false);
      }
   }

   public boolean isFontAvailable(String s) {
      for (String s2 : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
         if (Objects.equals(s.toUpperCase(), s2.toUpperCase())) {
            return true;
         }
      }

      return false;
   }

   public void drawOrderedText(DrawContext context, OrderedText orderedText, int i, int i2, Color color) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()) {
         Class<Font> classValue = Font.class;
         if (((Font)GGBoyClient.moduleManager.getModule(classValue)).customFont2.getValue() && this.customFont != null) {
            this.customFont.drawOrderedText(context.getMatrices(), orderedText, i, i2, color.getRGB(), false);
            return;
         }
      }

      context.drawText(mc.textRenderer, orderedText, i, i2, color.getRGB(), false);
   }

   public int getStringWidth(String s) {
      return ((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
            && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
            && this.customFont != null
         ? (int)this.customFont.getStringWidth(s) + ((Font)GGBoyClient.moduleManager.getModule(Font.class)).widthOffset.getValue().intValue()
         : mc.textRenderer.getWidth(s);
   }

   @Generated
   public void setSecondaryFont(CustomFont customFont) {
      this.secondaryFont = customFont;
   }

   @Generated
   public CustomFont getCustomFont() {
      return this.customFont;
   }

   @Generated
   public void setCustomFont(CustomFont customFont) {
      this.customFont = customFont;
   }

   public void drawRainbowString(DrawContext context, String s, int i, int i2, long l) {
      MutableText empty = Text.empty();
      int[] ints = new int[]{0};
      Text.literal(s).asOrderedText().accept((arg, arg2, arg3) -> {
         MutableText empty2 = Text.empty();
         if (arg2.getColor() == null) {
            long l2 = ints[0] * l;
            Color color = ColorUtil.rainbowOpaque(l2);
            MutableText mutableText = Text.literal(String.valueOf(Character.toChars(arg3)));
            Style style = Style.EMPTY.withColor(TextColor.fromRgb(color.getRGB()));
            empty2.append(mutableText.setStyle(style));
         } else {
            empty2.append(Text.literal(String.valueOf(Character.toChars(arg3))).setStyle(arg2));
         }

         empty.append(empty2);
         ints[0]++;
         return true;
      });
      GGBoyClient.fontManager.drawOrderedTextShadow(context, empty.asOrderedText(), i, i2, Color.WHITE);
   }

   @Generated
   public void setFallbackFont(CustomFont customFont) {
      this.fallbackFont = customFont;
   }

   public float getShadowOffset() {
      if (Objects.equals("None".toUpperCase(), ((Font)GGBoyClient.moduleManager.getModule(Font.class)).shadowMode.getValue().toUpperCase())) {
         return 0.0F;
      } else {
         return Objects.equals("Custom".toUpperCase(), ((Font)GGBoyClient.moduleManager.getModule(Font.class)).shadowMode.getValue().toUpperCase())
            ? ((Font)GGBoyClient.moduleManager.getModule(Font.class)).shadowOffset.getValue().floatValue()
            : 1.0F;
      }
   }

   @Generated
   public CustomFont getFallbackFont() {
      return this.fallbackFont;
   }

   public void drawOrderedTextShadow(DrawContext context, OrderedText orderedText, int i, int i2, Color color) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && this.customFont != null) {
         String value = ((Font)GGBoyClient.moduleManager.getModule(Font.class)).shadowMode.getValue();
         if (!Objects.equals("None".toUpperCase(), value.toUpperCase())) {
            this.customFont.drawOrderedText(context.getMatrices(), orderedText, i + this.getShadowOffset(), i2 + this.getShadowOffset(), color.getRGB(), true);
         }

         this.customFont.drawOrderedText(context.getMatrices(), orderedText, i, i2, color.getRGB(), false);
      } else {
         context.drawText(mc.textRenderer, orderedText, i, i2, color.getRGB(), true);
      }
   }

   public void drawStringNoShadow(DrawContext context, String s, int i, int i2, Color color) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()) {
         Class<Font> classValue = Font.class;
         if (((Font)GGBoyClient.moduleManager.getModule(classValue)).customFont2.getValue() && this.customFont != null) {
            this.customFont.drawString(context.getMatrices(), s, i, i2, color.getRGB(), false);
            return;
         }
      }

      TextRenderer textRenderer = mc.textRenderer;
      int i3 = color.getRGB();
      TextRenderer textRenderer2 = textRenderer;
      context.drawText(textRenderer2, s, i, i2, i3, false);
   }

   public void drawStringAlt(DrawContext context, String s, int i, int i2, Color color) {
      if (this.fallbackFont != null) {
         if (!Objects.equals("None".toUpperCase(), ((Font)GGBoyClient.moduleManager.getModule(Font.class)).shadowMode.getValue().toUpperCase())) {
            this.fallbackFont.drawString(context.getMatrices(), s, i + this.getShadowOffset(), i2 + this.getShadowOffset(), color.getRGB(), true);
         }

         this.fallbackFont.drawString(context.getMatrices(), s, i, i2, color.getRGB(), false);
      } else {
         context.drawText(mc.textRenderer, s, i, i2, color.getRGB(), true);
      }
   }

   public int getFontHeight() {
      return ((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
            && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
            && this.customFont != null
         ? (int)this.customFont.getFontHeight() + ((Font)GGBoyClient.moduleManager.getModule(Font.class)).heightOffset.getValue().intValue()
         : 9;
   }

   public void drawStringWorld(MatrixStack matrices, String s, int i, int i2, VertexConsumerProvider vertexConsumers, Color color) {
      RenderSystem.disableDepthTest();
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && this.customFont != null) {
         if (!Objects.equals("None".toUpperCase(), ((Font)GGBoyClient.moduleManager.getModule(Font.class)).shadowMode.getValue().toUpperCase())) {
            this.customFont.drawString(matrices, s, i + this.getShadowOffset(), i2 + this.getShadowOffset(), color.getRGB(), true);
         }

         this.customFont.drawString(matrices, s, i, i2, color.getRGB(), false);
      } else {
         ((TextRendererAccessor)mc.textRenderer)
            .invokeDrawLayer(
               s,
               i,
               i2,
               TextRendererAccessor.invokeTweakTransparency(color.getRGB()),
               true,
               matrices.peek().getPositionMatrix(),
               vertexConsumers,
               TextLayerType.SEE_THROUGH,
               0,
               0,
               false
            );
         mc.getBufferBuilders().getEntityVertexConsumers().draw();
         TextRendererAccessor textRenderer = (TextRendererAccessor)mc.textRenderer;
         float f = i;
         float f2 = i2;
         int i3 = TextRendererAccessor.invokeTweakTransparency(color.getRGB());
         Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
         boolean flag = false;
         byte b = 0;
         byte b2 = 0;
         TextLayerType SEE_THROUGH = TextLayerType.SEE_THROUGH;
         Matrix4f matrix = positionMatrix;
         boolean flag2 = false;
         int i4 = i3;
         float f3 = f2;
         float f4 = f;
         textRenderer.invokeDrawLayer(s, f4, f3, i4, flag2, matrix, vertexConsumers, SEE_THROUGH, b2, b, flag);
         mc.getBufferBuilders().getEntityVertexConsumers().draw();
      }

      RenderSystem.enableDepthTest();
   }
}
