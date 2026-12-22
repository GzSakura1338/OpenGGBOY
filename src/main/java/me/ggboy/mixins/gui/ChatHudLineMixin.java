package me.ggboy.mixins.gui;

import me.ggboy.api.ducks.ClientMessageLineAccess;
import net.minecraft.client.gui.hud.ChatHudLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
@Mixin(ChatHudLine.class)
public class ChatHudLineMixin implements ClientMessageLineAccess {
   @Unique
   private boolean clientMessage = false;
   @Unique
   private String clientIdentifier = "";

   @Override
   public boolean sydney$isClientMessage() {
      return this.clientMessage;
   }

   @Override
   public void sydney$setClientMessage(boolean clientMessage) {
      this.clientMessage = clientMessage;
   }

   @Override
   public String sydney$getClientIdentifier() {
      return this.clientIdentifier;
   }

   @Override
   public void sydney$setClientIdentifier(String clientIdentifier) {
      this.clientIdentifier = clientIdentifier;
   }
}
