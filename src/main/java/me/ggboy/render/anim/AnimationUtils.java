package me.ggboy.render.anim;

import net.minecraft.util.math.MathHelper;
public class AnimationUtils {
   public static long getElapsedMillis(long l) {
      return System.currentTimeMillis() - l;
   }

   public static float getProgress(long l, int i) {
      return MathHelper.clamp((float)(System.currentTimeMillis() - l) / i, 0.0F, 1.0F);
   }

   public static float ease(float f, Easing easing) {
      return switch (easing) {
         case EASE_IN_SINE -> easeInSine(f);
         case EASE_OUT_SINE -> (float)Math.sin(f * Math.PI / 2.0);
         case EASE_IN_CUBIC -> f * f * f;
         case EASE_OUT_CUBIC -> (float)(1.0 - Math.pow(1.0F - f, 3.0));
         case EASE_IN_QUAD -> f * f;
         case EASE_OUT_QUAD -> 1.0F - (1.0F - f) * (1.0F - f);
         case EASE_IN_QUART -> f * f * f * f;
         case EASE_OUT_QUART -> (float)(1.0 - Math.pow(1.0F - f, 4.0));
         case EASE_IN_ELASTIC -> easeInElastic(f);
         case EASE_OUT_ELASTIC -> easeOutElastic(f);
         case EASE_IN_OUT_ELASTIC -> easeInOutElastic(f);
         default -> f;
      };
   }

   private static float easeInOutElastic(float f) {
      return f == 0.0F
         ? 0.0F
         : (float)(
            f == 1.0F
               ? 1.0
               : (
                  f < 0.5
                     ? -(Math.pow(2.0, 20.0F * f - 10.0F) * Math.sin((20.0F * f - 11.125) * 1.3962634801864624)) / 2.0
                     : Math.pow(2.0, -20.0F * f + 10.0F) * Math.sin((20.0F * f - 11.125) * 1.3962634801864624) / 2.0 + 1.0
               )
         );
   }

   private static float easeInSine(float f) {
      return (float)(1.0 - Math.cos(f * Math.PI / 2.0));
   }

   private static float easeOutElastic(float f) {
      return f == 0.0F
         ? 0.0F
         : (float)(f == 1.0F ? 1.0 : Math.pow(2.0, -10.0F * f) * Math.sin((f * 10.0F - 0.75) * (float) (Math.PI * 2.0 / 3.0)) + 1.0);
   }

   private static float easeInElastic(float f) {
      return f == 0.0F
         ? 0.0F
         : (float)(f == 1.0F ? 1.0 : -Math.pow(2.0, 10.0F * f - 10.0F) * Math.sin((f * 10.0F - 10.75) * (float) (Math.PI * 2.0 / 3.0)));
   }
}
