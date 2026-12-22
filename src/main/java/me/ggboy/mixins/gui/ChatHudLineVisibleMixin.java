package me.ggboy.mixins.gui;

import me.ggboy.api.ducks.ClientMessageAccess;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
@Mixin(Visible.class)
public class ChatHudLineVisibleMixin implements ClientMessageAccess {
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
