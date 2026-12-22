package me.ggboy.render.color;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import net.minecraft.util.Formatting;
public class ColorUtil {
   public static Color rainbowColor(long l, float f2, float f3, int i, long l2) {
      l = Math.clamp(l, 1, 20);
      float f4 = (float)((System.currentTimeMillis() + l2) % (10500L - 500L * l)) / (10500.0F - 500.0F * (float)l);
      Color color = new Color(Color.HSBtoRGB(Math.clamp(f4, 0.0F, 1.0F), Math.clamp(f2, 0.0F, 1.0F), Math.clamp(f3, 0.0F, 1.0F)));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), i);
   }

   public static Color pulseBrightness(Color color, long l, int i, long l2) {
      l = Math.max(1L, Math.min(l, 20L));
      float[] floats = new float[3];
      Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), floats);
      float f2 = (float)((System.currentTimeMillis() + l2) % (10500L - 500L * l)) / (10500.0F - 500.0F * (float)l);
      float f3 = Math.abs(f2 * 2.0F % 2.0F - 1.0F);
      floats[2] = 0.5F + 0.5F * f3;
      Color color2 = new Color(Color.HSBtoRGB(floats[0], floats[1], floats[2]));
      return new Color(color2.getRed(), color2.getGreen(), color2.getBlue(), i);
   }

   public static Color getClientRainbowColor(int i) {
      long l = ((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).rainbowSpeed.getValue().longValue();
      float f2 = ((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).rainbowSaturation.getValue().floatValue()
         / 100.0F;
      float f3 = ((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).rainbowBrightness.getValue().floatValue() / 100.0F;
      float f4 = f2;
      long l2 = l;
      return rainbowColor(l2, f4, f3, i, 0L);
   }

   public static Color pulseAlphaDefault(Color color) {
      return pulseAlpha(color, 15L);
   }

   public static ColorValue getLightBlue40() {
      return new ColorValue(new Color(130, 202, 255, 40), true, false);
   }

   public static boolean isValidHexColor(String s) {
      if (s.startsWith("#")) {
         s = s.substring(1);
      }

      if (s.length() != 3 && s.length() != 6) {
         return false;
      } else {
         for (int i = 0; i < s.length(); i++) {
            if ((s.charAt(i) < '0' || s.charAt(i) > '\t')
               && (s.charAt(i) < 'a' || s.charAt(i) > 'f')
               && s.charAt(i) < 'A'
               && s.charAt(i) > 'F') {
               return false;
            }
         }

         return true;
      }
   }

   public static Color rainbowColorNoOffset(long l, float f2, float f3, int i) {
      return rainbowColor(l, f2, f3, i, 0L);
   }

   public static ColorValue getLightBlue() {
      return new ColorValue(new Color(130, 202, 255), true, false);
   }

   public static ColorValue getLightBlue120() {
      return new ColorValue(new Color(130, 202, 255, 120), true, false);
   }

   public static Color pulseAlpha(Color color, long l) {
      l = Math.max(1L, Math.min(l, 20L));
      double d = Math.sin((Math.PI * 2) * ((float)l / 20.0F) * ((float)(System.currentTimeMillis() - GGBoyClient.START_TIME) / 1000.0F));
      double d2 = (d + 1.0) / 2.0;
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(color.getAlpha() * d2));
   }

   public static Color withAlpha(Color color, int i) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), i);
   }

   public static Color getClientColor() {
      return ((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).color.getColor();
   }

   public static Color getClientColorWithAlpha(int i) {
      return withAlpha(((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).color.getColor(), i);
   }

   public static Color getClientRainbowOpaque() {
      return getClientRainbowColor(255);
   }

   public static Color rainbowFromSettings(int i, long l) {
      return rainbowColor(
         ((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).rainbowSpeed.getValue().longValue(),
         ((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).rainbowSaturation.getValue().floatValue() / 100.0F,
         ((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).rainbowBrightness.getValue().floatValue() / 100.0F,
         i,
         l
      );
   }

   public static Color colorFromHash(String s) {
      int i = s.hashCode();
      return new Color((i & 0xFF0000) >> 16, (i & 0xFF00) >> 8, i & 0xFF);
   }

   public static Color pulseFromSettings(Color color, long l) {
      return pulseBrightness(
         color, ((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).rainbowSpeed.getValue().longValue(), 255, l
      );
   }

   public static Formatting getWarningFormatting() {
      return Formatting.YELLOW;
   }

   public static Color rainbowOpaque(long l) {
      return rainbowFromSettings(255, l);
   }

   public static Formatting getPingFormatting(int i) {
      if (i == 1) {
         return Formatting.GREEN;
      } else if (i == 2) {
         return Formatting.DARK_GREEN;
      } else if (i == 3) {
         return Formatting.YELLOW;
      } else if (i == 4) {
         return Formatting.GOLD;
      } else {
         return i == 5 ? Formatting.RED : Formatting.DARK_RED;
      }
   }

   public static Formatting getTpsFormatting(double d) {
      if (d > 18.0) {
         return Formatting.GREEN;
      } else if (d > 16.0) {
         return Formatting.DARK_GREEN;
      } else if (d > 12.0) {
         return Formatting.YELLOW;
      } else if (d > 8.0) {
         return Formatting.GOLD;
      } else {
         return d > 5.0 ? Formatting.RED : Formatting.DARK_RED;
      }
   }
}
