package me.ggboy.render.anim;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;
@Environment(EnvType.CLIENT)
public record KineticAnimationState(
   float raiseProgress,
   float raiseProgressStart,
   float raiseProgressMiddle,
   float raiseProgressEnd,
   float swayProgress,
   float lowerProgress,
   float raiseBackProgress,
   float swayIntensity,
   float swayScaleSlow,
   float swayScaleFast
) {
   public static KineticAnimationState compute(KineticWeapon kineticWeapon, float f) {
      int i = kineticWeapon.delayTicks();
      int i2 = (Integer)kineticWeapon.dismountConditions().map(KineticCondition::maxDurationTicks).orElse(0) + i;
      int i3 = i2 - 20;
      int i4 = (Integer)kineticWeapon.knockbackConditions().map(KineticCondition::maxDurationTicks).orElse(0) + i;
      int i5 = i4 - 40;
      int i6 = (Integer)kineticWeapon.damageConditions().map(KineticCondition::maxDurationTicks).orElse(0) + i;
      float f2 = KineticAnimations.lerpProgress(f, 0.0F, i);
      float f3 = KineticAnimations.lerpProgress(f2, 0.0F, 0.5F);
      float f4 = KineticAnimations.lerpProgress(f2, 0.5F, 0.8F);
      float f5 = KineticAnimations.lerpProgress(f2, 0.8F, 1.0F);
      float f6 = KineticAnimations.lerpProgress(f, i3, i5);
      float f7 = KineticAnimations.easeOutCubic(KineticAnimations.easeInOutElastic(KineticAnimations.lerpProgress(f - 20.0F, i5, i4)));
      float f8 = KineticAnimations.lerpProgress(f, i6 - 5, i6);
      float f9 = 2.0F * KineticAnimations.easeOutCirc(f6) - 2.0F * KineticAnimations.easeInCirc(f8);
      float f10 = MathHelper.sin(f * 19.0F * (float) (Math.PI / 180.0)) * f9;
      float f11 = MathHelper.sin(f * 30.0F * (float) (Math.PI / 180.0)) * f9;
      return new KineticAnimationState(f2, f3, f4, f5, f6, f7, f8, f9, f10, f11);
   }

   public static KineticAnimationState forItem(Item item, float f) {
      KineticWeapon kineticWeapon = (KineticWeapon)KineticAnimations.kineticWeapons.get(item);
      return compute(kineticWeapon, f);
   }
}
