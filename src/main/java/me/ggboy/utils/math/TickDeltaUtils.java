package me.ggboy.utils.math;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.util.math.MathHelper;
public class TickDeltaUtils {
   public static double stepTowards(double d, double d2, double d3) {
      if (Math.max(d2, d) - Math.min(d2, d) < 0.001) {
         return d2;
      } else {
         byte b;
         if (d3 < 0.0) {
            b = -1;
            d3 *= -1.0;
         } else {
            b = 1;
         }

         double d4 = d2 - d;
         double d5 = d4 * MinecraftAccess.mc.getRenderTickCounter().getTickDelta(true) / (1.0 / d3);
         if (d4 < 0.0 && d5 < d4) {
            d5 = d4;
         } else if (d4 > 0.0 && d5 >= d4) {
            d5 = d4;
         }

         return d + d5 * b;
      }
   }

   public static float getTickDelta() {
      return MinecraftAccess.mc.getRenderTickCounter().getTickDelta(true);
   }

   public static double lerpByTickDelta(double d, double d2) {
      return MathHelper.lerp((double)MinecraftAccess.mc.getRenderTickCounter().getTickDelta(true), d, d2);
   }
}
