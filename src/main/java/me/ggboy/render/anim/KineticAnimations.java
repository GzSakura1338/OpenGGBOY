package me.ggboy.render.anim;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.state.ArmedEntityRenderState;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
@Environment(EnvType.CLIENT)
public class KineticAnimations {
   public static final Map<Object, KineticWeapon> kineticWeapons = new HashMap<>();

   public static float lerpProgress(float f, float f2, float f3) {
      return MathHelper.clamp(MathHelper.getLerpProgress(f, f2, f3), 0.0F, 1.0F);
   }

   public static float easeInOutBack(float f) {
      if (f < 0.5F) {
         return 4.0F * f * f * (7.189819F * f - 2.5949094F) / 2.0F;
      } else {
         float f2 = 2.0F * f - 2.0F;
         return (f2 * f2 * (3.5949094F * f2 + 2.5949094F) + 2.0F) / 2.0F;
      }
   }

   public static float easeOutQuart(float f) {
      return 1.0F - MathHelper.square(MathHelper.square(1.0F - f));
   }

   static {
      kineticWeapons.put(
         Items.WOODEN_SWORD,
         new KineticWeapon(
            10,
            15,
            0.38F,
            0.7F,
            Optional.of(KineticCondition.byMinSpeed(100, 14.0F)),
            Optional.of(KineticCondition.byMinSpeed(200, 5.1F)),
            Optional.of(KineticCondition.byMinRelativeSpeed(300, 4.6F))
         )
      );
      kineticWeapons.put(
         Items.STONE_SWORD,
         new KineticWeapon(
            10,
            14,
            0.38F,
            0.82F,
            Optional.of(KineticCondition.byMinSpeed(90, 10.0F)),
            Optional.of(KineticCondition.byMinSpeed(180, 5.1F)),
            Optional.of(KineticCondition.byMinRelativeSpeed(275, 4.6F))
         )
      );
      kineticWeapons.put(
         Items.IRON_SWORD,
         new KineticWeapon(
            10,
            12,
            0.38F,
            0.95F,
            Optional.of(KineticCondition.byMinSpeed(50, 8.0F)),
            Optional.of(KineticCondition.byMinSpeed(135, 5.1F)),
            Optional.of(KineticCondition.byMinRelativeSpeed(225, 4.6F))
         )
      );
      kineticWeapons.put(
         Items.GOLDEN_SWORD,
         new KineticWeapon(
            10,
            14,
            0.38F,
            0.7F,
            Optional.of(KineticCondition.byMinSpeed(70, 10.0F)),
            Optional.of(KineticCondition.byMinSpeed(170, 5.1F)),
            Optional.of(KineticCondition.byMinRelativeSpeed(275, 4.6F))
         )
      );
      kineticWeapons.put(
         Items.DIAMOND_SWORD,
         new KineticWeapon(
            10,
            10,
            0.38F,
            1.075F,
            Optional.of(KineticCondition.byMinSpeed(60, 7.5F)),
            Optional.of(KineticCondition.byMinSpeed(130, 5.1F)),
            Optional.of(KineticCondition.byMinRelativeSpeed(200, 4.6F))
         )
      );
      kineticWeapons.put(
         Items.NETHERITE_SWORD,
         new KineticWeapon(
            10,
            8,
            0.38F,
            1.2F,
            Optional.of(KineticCondition.byMinSpeed(50, 7.0F)),
            Optional.of(KineticCondition.byMinSpeed(110, 5.1F)),
            Optional.of(KineticCondition.byMinRelativeSpeed(175, 4.6F))
         )
      );
   }

   public static float easeInCirc(float f) {
      return (float)(-Math.sqrt(1.0F - f * f)) + 1.0F;
   }

   public static float easeOutBack(float f) {
      float f2 = f - 1.0F;
      return 1.0F + 2.70158F * (f2 * f2 * f2) + 1.70158F * MathHelper.square(f - 1.0F);
   }

   public static float easeInOutElastic(float f) {
      if (f == 0.0F) {
         return 0.0F;
      } else if (f == 1.0F) {
         return 1.0F;
      } else {
         double d = Math.sin((20.0 * f - 11.125) * 1.3962634801864624);
         return f < 0.5F ? (float)(-(Math.pow(2.0, 20.0 * f - 10.0) * d) / 2.0) : (float)(Math.pow(2.0, -20.0 * f + 10.0) * d / 2.0 + 1.0);
      }
   }

   public static float easeInOutExpo(float f) {
      if (f < 0.5F) {
         return f == 0.0F ? 0.0F : (float)(Math.pow(2.0, 20.0 * f - 10.0) / 2.0);
      } else {
         return f == 1.0F ? 1.0F : (float)((2.0 - Math.pow(2.0, -20.0 * f + 10.0)) / 2.0);
      }
   }

   public static float easeOutCubic(float f) {
      float f2 = 1.0F - f;
      return 1.0F - f2 * f2 * f2;
   }

   public static void applyArmPose(ModelPart modelPart, ModelPart modelPart2, boolean flag, ItemStack stack, BipedEntityRenderState bipedEntityRenderState) {
      int i = flag ? 1 : -1;
      modelPart.yaw = -0.1F * i + modelPart2.yaw;
      modelPart.pitch = (float) (-Math.PI / 2) + modelPart2.pitch + 0.8F;
      if (bipedEntityRenderState.isGliding || bipedEntityRenderState.leaningPitch > 0.0F) {
         modelPart.pitch -= 0.9599311F;
      }

      modelPart.yaw = (float) (Math.PI / 180.0) * Math.clamp((180.0F / (float)Math.PI) * modelPart.yaw, -60.0F, 60.0F);
      modelPart.pitch = (float) (Math.PI / 180.0) * Math.clamp((180.0F / (float)Math.PI) * modelPart.pitch, -120.0F, 30.0F);
      if (!(bipedEntityRenderState.itemUseTime <= 0.0F) && (!bipedEntityRenderState.isUsingItem || bipedEntityRenderState.activeHand == (flag ? Hand.MAIN_HAND : Hand.OFF_HAND))) {
         KineticWeapon kineticWeapon = (KineticWeapon)kineticWeapons.get(stack.getItem());
         if (kineticWeapon != null) {
            KineticAnimationState kineticAnimationState = KineticAnimationState.compute(kineticWeapon, bipedEntityRenderState.itemUseTime);
            modelPart.yaw = modelPart.yaw + -i * kineticAnimationState.swayScaleFast() * (float) (Math.PI / 180.0) * kineticAnimationState.swayIntensity() * 1.0F;
            modelPart.roll = modelPart.roll + -i * kineticAnimationState.swayScaleSlow() * (float) (Math.PI / 180.0) * kineticAnimationState.swayIntensity() * 0.5F;
            modelPart.pitch = modelPart.pitch
               + (float) (Math.PI / 180.0)
                  * (
                     -40.0F * kineticAnimationState.raiseProgressStart()
                        + 30.0F * kineticAnimationState.raiseProgressMiddle()
                        + -20.0F * kineticAnimationState.raiseProgressEnd()
                        + 20.0F * kineticAnimationState.lowerProgress()
                        + 10.0F * kineticAnimationState.raiseBackProgress()
                        + 0.6F * kineticAnimationState.swayScaleSlow() * kineticAnimationState.swayIntensity()
                  );
         }
      }
   }

   private static float easeRaise(float f) {
      float f2 = MathHelper.clamp(MathHelper.getLerpProgress(f, 1.0F, 3.0F), 0.0F, 1.0F);
      float f3 = 1.0F - MathHelper.square(MathHelper.square(1.0F - f2));
      float f4 = MathHelper.clamp(MathHelper.getLerpProgress(f, 3.0F, 10.0F), 0.0F, 1.0F);
      return 0.4F * (f3 - -(MathHelper.cos((float) Math.PI * f4) - 1.0F) / 2.0F);
   }

   public static float easeOutCirc(float f) {
      return (float)Math.sqrt(1.0F - MathHelper.square(f - 1.0F));
   }

   public static float easeInOutSine(float f) {
      return -(MathHelper.cos((float) Math.PI * f) - 1.0F) / 2.0F;
   }

   public static void applyThirdPerson(ArmedEntityRenderState armedEntityRenderState, MatrixStack matrices, float f, Arm arm, ItemStack stack) {
      KineticWeapon kineticWeapon = (KineticWeapon)kineticWeapons.get(stack.getItem());
      if (kineticWeapon != null && f != 0.0F) {
         float f2 = MathHelper.clamp(MathHelper.getLerpProgress(0.0F, 0.05F, 0.2F), 0.0F, 1.0F);
         float f3 = f2 * f2;
         float f4 = easeInOutExpo(MathHelper.clamp(MathHelper.getLerpProgress(0.0F, 0.4F, 1.0F), 0.0F, 1.0F));
         KineticAnimationState kineticAnimationState = KineticAnimationState.compute(kineticWeapon, f);
         int i = arm == Arm.RIGHT ? 1 : -1;
         float f5 = 1.0F - easeOutBack(1.0F - kineticAnimationState.raiseProgress());
         float f6 = easeRaise(0.0F);
         matrices.translate(0.0, -f6 * 0.4, (double)(-kineticWeapon.forwardMovement() * (f5 - kineticAnimationState.raiseBackProgress()) + f6));
         matrices.multiply(
            RotationAxis.NEGATIVE_X.rotationDegrees(70.0F * (kineticAnimationState.raiseProgress() - kineticAnimationState.raiseBackProgress()) - 40.0F * (f3 - f4)),
            0.0F,
            -0.03125F,
            0.125F
         );
         matrices.multiply(
            RotationAxis.POSITIVE_Y.rotationDegrees(i * 90 * (kineticAnimationState.raiseProgress() - kineticAnimationState.swayProgress() + 3.0F * f4 + f3)), 0.0F, 0.0F, 0.125F
         );
      }
   }

   public static void applyFirstPerson(Item item, float f, MatrixStack matrices, float f2, Arm arm, ItemStack stack) {
      if (kineticWeapons.containsKey(item)) {
         KineticAnimationState kineticAnimationState = KineticAnimationState.forItem(item, f2);
         int i = arm == Arm.RIGHT ? 1 : -1;
         matrices.translate(
            (double)(i * (kineticAnimationState.raiseProgress() * 0.15F + kineticAnimationState.raiseProgressEnd() * -0.05F + kineticAnimationState.swayProgress() * -0.1F + kineticAnimationState.swayScaleSlow() * 0.005F)),
            (double)(kineticAnimationState.raiseProgress() * -0.075F + kineticAnimationState.raiseProgressMiddle() * 0.075F + kineticAnimationState.swayScaleFast() * 0.01F),
            kineticAnimationState.raiseProgressStart() * 0.05 + kineticAnimationState.raiseProgressEnd() * -0.05 + kineticAnimationState.swayScaleSlow() * 0.005F
         );
         matrices.multiply(
            RotationAxis.POSITIVE_X
               .rotationDegrees(
                  -65.0F * easeInOutBack(kineticAnimationState.raiseProgress()) - 35.0F * kineticAnimationState.lowerProgress() + 100.0F * kineticAnimationState.raiseBackProgress() + -0.5F * kineticAnimationState.swayScaleFast()
               ),
            0.0F,
            0.1F,
            0.0F
         );
         RotationAxis NEGATIVE_Y = RotationAxis.NEGATIVE_Y;
         float f3 = i;
         float f4 = kineticAnimationState.raiseProgress();
         matrices.multiply(
            NEGATIVE_Y.rotationDegrees(
               f3
                  * (
                     -90.0F * MathHelper.clamp(MathHelper.getLerpProgress(f4, 0.5F, 0.55F), 0.0F, 1.0F)
                        + 90.0F * kineticAnimationState.swayProgress()
                        + 2.0F * kineticAnimationState.swayScaleSlow()
                  )
            ),
            i * 0.15F,
            0.0F,
            0.0F
         );
         matrices.translate(0.0F, -easeRaise(f), 0.0F);
      }
   }
}
