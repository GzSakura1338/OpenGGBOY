package me.ggboy.mixins.network;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.message.MessageHandler;
import net.minecraft.network.message.MessageType.Parameters;
import net.minecraft.network.message.SignedMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MessageHandler.class)
public class MessageHandlerMixin {
   @Inject(method = "onChatMessage", at = @At("HEAD"))
   private void onChatMessage(SignedMessage message, GameProfile sender, Parameters params, CallbackInfo info) {
   }
}
