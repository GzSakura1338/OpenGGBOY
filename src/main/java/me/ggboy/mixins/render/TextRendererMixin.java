package me.ggboy.mixins.render;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.core.Font;
import net.minecraft.client.font.BitmapFont;
import net.minecraft.client.font.FontStorage;
import net.minecraft.client.font.Glyph;
import net.minecraft.client.font.TextRenderer.Drawer;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(TextRenderer.class)
public class TextRendererMixin {
   @Final
   @Shadow
   boolean validateAdvance;

   @Shadow
   private static int tweakTransparency(int argb) {
      return 0;
   }

   @Shadow
   FontStorage getFontStorage(Identifier id) {
      return null;
   }

   @Inject(
      method = "drawLayer(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/font/TextRenderer$TextLayerType;IIZ)F",
      at = @At("HEAD"),
      cancellable = true
   )
   private void drawLayer$String(
      String text,
      float x,
      float y,
      int color,
      boolean shadow,
      Matrix4f matrix,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType layerType,
      int backgroundColor,
      int light,
      boolean swapZIndex,
      CallbackInfoReturnable<Float> info
   ) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).global.getValue()) {
         MatrixStack matrices = new MatrixStack();
         matrices.push();
         matrices.multiplyPositionMatrix(matrix);
         if (shadow) {
            GGBoyClient.fontManager
               .getCustomFont()
               .drawString(matrices, text, x + GGBoyClient.fontManager.getShadowOffset(), y + GGBoyClient.fontManager.getShadowOffset(), color, true);
         }

         GGBoyClient.fontManager.getCustomFont().drawString(matrices, text, x, y, color, false);
         matrices.pop();
         info.setReturnValue(x + GGBoyClient.fontManager.getCustomFont().getStringWidth(text));
      }
   }

   @Inject(
      method = "drawLayer(Lnet/minecraft/text/OrderedText;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/font/TextRenderer$TextLayerType;IIZ)F",
      at = @At("HEAD"),
      cancellable = true
   )
   private void drawLayer$OrderedText(
      OrderedText text,
      float x,
      float y,
      int color,
      boolean shadow,
      Matrix4f matrix,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType layerType,
      int underlineColor,
      int light,
      boolean swapZIndex,
      CallbackInfoReturnable<Float> info
   ) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).global.getValue()) {
         MatrixStack matrices = new MatrixStack();
         matrices.push();
         matrices.multiplyPositionMatrix(matrix);
         if (shadow) {
            GGBoyClient.fontManager
               .getCustomFont()
               .drawOrderedText(matrices, text, x + GGBoyClient.fontManager.getShadowOffset(), y + GGBoyClient.fontManager.getShadowOffset(), color, true);
         }

         GGBoyClient.fontManager.getCustomFont().drawOrderedText(matrices, text, x, y, color, false);
         matrices.pop();
         info.setReturnValue(x + GGBoyClient.fontManager.getCustomFont().getOrderedTextWidth(text));
      }
   }

   @Inject(method = "getWidth(Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
   private void getWidth(String text, CallbackInfoReturnable<Integer> info) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).global.getValue()) {
         info.setReturnValue(GGBoyClient.fontManager.getStringWidth(text));
      }
   }

   @Inject(method = "getWidth(Lnet/minecraft/text/StringVisitable;)I", at = @At("HEAD"), cancellable = true)
   private void getWidth(StringVisitable text, CallbackInfoReturnable<Integer> info) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).global.getValue()) {
         info.setReturnValue(GGBoyClient.fontManager.getStringWidth(text.getString()));
      }
   }

   @Inject(method = "getWidth(Lnet/minecraft/text/OrderedText;)I", at = @At("HEAD"), cancellable = true)
   private void getWidth(OrderedText text, CallbackInfoReturnable<Integer> info) {
      if (((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).customFont2.getValue()
         && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).global.getValue()) {
         info.setReturnValue((int)GGBoyClient.fontManager.getCustomFont().getOrderedTextWidth(text));
      }
   }

   @Inject(method = "drawWithOutline", at = @At("HEAD"), cancellable = true)
   private void drawWithOutline(
      OrderedText text, float x, float y, int color, int outlineColor, Matrix4f matrix, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci
   ) {
      ci.cancel();
      int i = tweakTransparency(outlineColor);
      TextRenderer textRenderer = (TextRenderer)((Object) this);
      Objects.requireNonNull((TextRenderer)((Object) this));
      Drawer drawer = textRenderer.new Drawer(vertexConsumers, 0.0F, 0.0F, i, false, matrix, TextLayerType.NORMAL, light);

      for (int j = -1; j <= 1; j++) {
         for (int k = -1; k <= 1; k++) {
            if (j != 0 || k != 0) {
               float[] fs = new float[]{x};
               int finalJ = j;
               int finalK = k;
               text.accept(
                  (index, style, codePoint) -> {
                     boolean bl = style.isBold();
                     FontStorage fontStorage = this.getFontStorage(style.getFont());
                     Glyph glyph = fontStorage.getGlyph(codePoint, this.validateAdvance);
                     float shadowOffset = glyph.getShadowOffset();
                     if (GGBoyClient.moduleManager != null
                        && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
                        && !((Font)GGBoyClient.moduleManager.getModule(Font.class)).shadowMode.getValue().equalsIgnoreCase("Default")
                        && glyph instanceof BitmapFont) {
                        shadowOffset = GGBoyClient.fontManager.getShadowOffset();
                     }

                     drawer.x = fs[0] + finalJ * shadowOffset;
                     drawer.y = y + finalK * shadowOffset;
                     fs[0] += glyph.getAdvance(bl);
                     return drawer.accept(index, style.withColor(i), codePoint);
                  }
               );
            }
         }
      }

      drawer.drawGlyphs();
      textRenderer = (TextRenderer)((Object) this);
      Objects.requireNonNull((TextRenderer)((Object) this));
      Drawer drawer2 = textRenderer.new Drawer(vertexConsumers, x, y, tweakTransparency(color), false, matrix, TextLayerType.POLYGON_OFFSET, light);
      text.accept(drawer2);
      drawer2.drawLayer(x);
   }
}
