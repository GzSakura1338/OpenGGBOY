package me.ggboy.mixins.client;

import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.KeyInputEvent;
import me.ggboy.events.impl.KeyOutputEvent;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Keyboard.class)
public class KeyboardMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(method = "onKey", at = @At("HEAD"))
   private void onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new KeyEvent(key, scancode, action, modifiers));
      if (window == this.client.getWindow().getHandle() && action == 1 && this.client.currentScreen == null) {
         GGBoyClient.EVENT_BUS.post(new KeyInputEvent(key, modifiers));
      }

      if (window == this.client.getWindow().getHandle() && action == 0 && this.client.currentScreen == null) {
         GGBoyClient.EVENT_BUS.post(new KeyOutputEvent(key, modifiers));
      }
   }
}
