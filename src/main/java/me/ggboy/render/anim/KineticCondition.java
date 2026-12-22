package me.ggboy.render.anim;
public record KineticCondition(int maxDurationTicks, float minSpeed, float minRelativeSpeed) {
   public static KineticCondition byMinSpeed(int i, float f) {
      return new KineticCondition(i, f, 0.0F);
   }

   public static KineticCondition byMinRelativeSpeed(int i, float f) {
      return new KineticCondition(i, 0.0F, f);
   }
}
