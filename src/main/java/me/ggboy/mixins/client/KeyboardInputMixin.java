package me.ggboy.mixins.client;

import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.KeyboardInputEvent;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(KeyboardInput.class)
public class KeyboardInputMixin extends Input {
   @Inject(method = "tick", at = @At("TAIL"))
   private void tick$TAIL(CallbackInfo info) {
      KeyboardInputEvent event = new KeyboardInputEvent(this.movementForward, this.movementSideways);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         this.movementForward = event.getForward();
         this.movementSideways = event.getSideways();
      }
   }
}
