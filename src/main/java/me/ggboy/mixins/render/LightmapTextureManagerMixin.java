package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.FullBright;
import me.ggboy.modules.visuals.NoRender;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
   @Shadow
   @Final
   private SimpleFramebuffer lightmapFramebuffer;

   @Inject(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gl/SimpleFramebuffer;endWrite()V", shift = Shift.BEFORE))
   private void update$endWrite(float delta, CallbackInfo info) {
      FullBright module = (FullBright)GGBoyClient.moduleManager.getModule(FullBright.class);
      if (GGBoyClient.moduleManager != null && module.isEnabled() && module.mode.getValue().equalsIgnoreCase("Gamma")) {
         this.lightmapFramebuffer.clear();
      }
   }

   @Inject(method = "getDarknessFactor(F)F", at = @At("HEAD"), cancellable = true)
   private void getDarknessFactor(float delta, CallbackInfoReturnable<Float> info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).blindness.getValue()) {
         info.setReturnValue(0.0F);
      }
   }
}
