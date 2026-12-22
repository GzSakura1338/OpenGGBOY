package me.ggboy.mixins.network;

import me.ggboy.auth.SessionCredentials;
import net.minecraft.client.session.Session;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Session.class)
public abstract class SessionMixin {
   @Shadow
   @Final
   private String username;

   @Shadow
   public abstract String getUsername();

   @Inject(method = "<init>", at = @At("TAIL"))
   private void onInit(CallbackInfo info) {
      SessionCredentials.username = this.username;
   }
}
