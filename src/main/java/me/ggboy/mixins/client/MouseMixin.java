package me.ggboy.mixins.client;

import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.MouseButtonEvent;
import me.ggboy.events.impl.MousePressEvent;
import me.ggboy.events.impl.MouseReleaseEvent;
import me.ggboy.events.impl.MouseScrollEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Mouse.class)
public class MouseMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(method = "onMouseButton", at = @At("HEAD"))
   private void onMouseButton(long window, int button, int action, int mods, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(MouseButtonEvent.create(button, action, mods));
      if (window == this.client.getWindow().getHandle() && action == 1 && this.client.currentScreen == null) {
         GGBoyClient.EVENT_BUS.post(new MousePressEvent(button));
      }

      if (window == this.client.getWindow().getHandle() && action == 0 && this.client.currentScreen == null) {
         GGBoyClient.EVENT_BUS.post(new MouseReleaseEvent(button));
      }
   }

   @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
   private void onMouseScroll(long window, double horizontal, double vertical, CallbackInfo info) {
      MouseScrollEvent event = MouseScrollEvent.create(vertical);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         info.cancel();
      }
   }
}
