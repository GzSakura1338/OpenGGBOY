package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.Freecam;
import me.ggboy.modules.visuals.MotionCamera;
import me.ggboy.modules.visuals.NoRender;
import me.ggboy.modules.visuals.ViewClip;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(Camera.class)
public class CameraMixin {
   @Shadow
   private boolean thirdPerson;

   @ModifyVariable(method = "clipToSpace", at = @At("HEAD"), ordinal = 0, argsOnly = true)
   private float modifyClipToSpace(float d) {
      if (!((ViewClip)GGBoyClient.moduleManager.getModule(ViewClip.class)).isEnabled()) {
         return d;
      } else {
         return ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).isEnabled()
            ? 0.0F
            : ((ViewClip)GGBoyClient.moduleManager.getModule(ViewClip.class)).distance.getValue().floatValue();
      }
   }

   @Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true)
   private void clipToSpace(float f, CallbackInfoReturnable<Float> info) {
      if (((ViewClip)GGBoyClient.moduleManager.getModule(ViewClip.class)).isEnabled()) {
         info.setReturnValue(f);
      }
   }

   @Inject(method = "getSubmersionType", at = @At("HEAD"), cancellable = true)
   private void getSubmersionType(CallbackInfoReturnable<CameraSubmersionType> info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).liquidOverlay.getValue()) {
         info.setReturnValue(CameraSubmersionType.NONE);
      }
   }

   @Inject(method = "update", at = @At("TAIL"))
   private void update$TAIL(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo info) {
      if (((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).isEnabled()) {
         this.thirdPerson = true;
      }
   }

   @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
   private void update$setRotation(Args args) {
      if (((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).isEnabled()) {
         args.setAll(((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedYaw(), ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedPitch());
      }
   }

   @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V"))
   private void update$setPos(Args args) {
      if (((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).isEnabled()) {
         args.setAll(((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedX(),
               ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedY(),
               ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedZ());
      } else if (((MotionCamera)GGBoyClient.moduleManager.getModule(MotionCamera.class)).getShouldHideViewModel()) {
         args.setAll(((MotionCamera)GGBoyClient.moduleManager.getModule(MotionCamera.class)).getInterpolatedX(),
               ((MotionCamera)GGBoyClient.moduleManager.getModule(MotionCamera.class)).getInterpolatedY(),
               ((MotionCamera)GGBoyClient.moduleManager.getModule(MotionCamera.class)).getInterpolatedZ());
      }
   }
}
