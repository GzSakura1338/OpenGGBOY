package me.ggboy.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.NoRender;
import net.minecraft.entity.LimbAnimator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(LimbAnimator.class)
public class LimbAnimatorMixin {
   @ModifyReturnValue(method = "getPos()F", at = @At("RETURN"))
   private float getPos(float original) {
      return ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
            && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).limbSwing.getValue()
         ? 0.0F
         : original;
   }

   @ModifyReturnValue(method = "getPos(F)F", at = @At("RETURN"))
   private float getPos2(float original) {
      return ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
            && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).limbSwing.getValue()
         ? 0.0F
         : original;
   }

   @ModifyReturnValue(method = "getSpeed()F", at = @At("RETURN"))
   private float getSpeed(float original) {
      return ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
            && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).limbSwing.getValue()
         ? 0.0F
         : original;
   }

   @ModifyReturnValue(method = "getSpeed(F)F", at = @At("RETURN"))
   private float getSpeed2(float original) {
      return ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
            && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).limbSwing.getValue()
         ? 0.0F
         : original;
   }
}
