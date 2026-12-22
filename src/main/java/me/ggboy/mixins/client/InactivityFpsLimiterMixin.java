package me.ggboy.mixins.client;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.misc.UnfocusedFPS;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.InactivityFpsLimiter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(InactivityFpsLimiter.class)
public class InactivityFpsLimiterMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(method = "update", at = @At("HEAD"), cancellable = true)
   private void getFramerateLimit(CallbackInfoReturnable<Integer> info) {
      if (((UnfocusedFPS)GGBoyClient.moduleManager.getModule(UnfocusedFPS.class)).isEnabled() && !this.client.isWindowFocused()) {
         info.setReturnValue(((UnfocusedFPS)GGBoyClient.moduleManager.getModule(UnfocusedFPS.class)).limit.getValue().intValue());
      }
   }
}
