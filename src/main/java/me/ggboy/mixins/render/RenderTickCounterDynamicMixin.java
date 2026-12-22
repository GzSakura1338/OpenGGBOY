package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.TimerEvent;
import net.minecraft.client.render.RenderTickCounter.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Dynamic.class)
public class RenderTickCounterDynamicMixin {
   @Shadow
   private float lastFrameDuration;

   @Inject(
      method = "beginRenderTick(J)I",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/RenderTickCounter$Dynamic;prevTimeMillis:J", opcode = 181)
   )
   private void onBeingRenderTick(long a, CallbackInfoReturnable<Integer> info) {
      TimerEvent timerEvent = new TimerEvent();
      GGBoyClient.EVENT_BUS.post(timerEvent);
      if (timerEvent.isModified()) {
         this.lastFrameDuration = this.lastFrameDuration * timerEvent.getMultiplier();
      } else {
         this.lastFrameDuration = this.lastFrameDuration * GGBoyClient.playerTracker.getTimerSpeed();
      }
   }
}
