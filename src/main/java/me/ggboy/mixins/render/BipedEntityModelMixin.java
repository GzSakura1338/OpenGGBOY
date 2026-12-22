package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.api.ducks.SpearingAccess;
import me.ggboy.modules.combat.SpearAura;
import me.ggboy.render.anim.KineticAnimations;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel.ArmPose;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BipedEntityModel.class)
public class BipedEntityModelMixin {
   @Shadow
   @Final
   public ModelPart leftArm;
   @Shadow
   @Final
   public ModelPart head;
   @Shadow
   @Final
   public ModelPart rightArm;

   @Inject(method = "positionRightArm", at = @At("RETURN"))
   private void positionRightArm(BipedEntityRenderState state, ArmPose armPose, CallbackInfo ci) {
      if (state instanceof SpearingAccess acc
         && acc.getSpearingHand() == Arm.RIGHT
         && acc.getSpearingItem() != null
         && ((SpearAura)GGBoyClient.moduleManager.getModule(SpearAura.class)).spearModel.getValue()) {
         KineticAnimations.applyArmPose(this.rightArm, this.head, true, acc.getSpearingItem(), state);
      }
   }

   @Inject(method = "positionLeftArm", at = @At("RETURN"))
   private void positionLefgArm(BipedEntityRenderState state, ArmPose armPose, CallbackInfo ci) {
      if (state instanceof SpearingAccess acc
         && acc.getSpearingHand() == Arm.RIGHT
         && acc.getSpearingItem() != null
         && ((SpearAura)GGBoyClient.moduleManager.getModule(SpearAura.class)).spearModel.getValue()) {
         KineticAnimations.applyArmPose(this.leftArm, this.head, false, acc.getSpearingItem(), state);
      }
   }
}
