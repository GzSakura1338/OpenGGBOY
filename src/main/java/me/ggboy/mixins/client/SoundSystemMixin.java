package me.ggboy.mixins.client;

import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.PlaySoundEvent;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SoundSystem.class)
public abstract class SoundSystemMixin {
   @Shadow
   public abstract void stop(SoundInstance soundInstance2);

   @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
   public void onPlay(SoundInstance soundInstance, CallbackInfo info) {
      PlaySoundEvent event = new PlaySoundEvent(soundInstance);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         info.cancel();
      }
   }
}
