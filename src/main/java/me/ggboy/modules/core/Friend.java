package me.ggboy.modules.core;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.MousePressEvent;
import me.ggboy.events.impl.SettingChangedEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ChatColors;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.StringSetting;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;
public class Friend extends Module {
   public BooleanSetting middleClick = new BooleanSetting("MiddleClick", "Adds whichever entity you middle click to your friends list.", true);
   public BooleanSetting friendlyFire = new BooleanSetting("FriendlyFire", "Disables the friend system and allows the attacking of friends.", false);
   public BooleanSetting friendMessage = new BooleanSetting("FriendMessage", "Sends a message to a player whenever you add them to your friends list.", false);
   public StringSetting content = new StringSetting(
      "Content",
      "The message that will be sent to the people you add. $player is placeholder for their name.",
      new BooleanVisibility(this.friendMessage, true),
      "/msg $player I have just added you to my friends list!"
   );

   public Friend() {
      super("Friend", "Allows you to manage the client's friend system.", ModuleCategory.CORE, true, false, false, 0);
      String s2 = "好友模块";
      this.setDescription(s2);
   }

   public void sendFriendMessage(String s2) {
      if (mc.world != null && mc.player != null) {
         if (this.friendMessage.getValue()) {
            if (!mc.getNetworkHandler()
               .getPlayerList()
               .stream()
               .noneMatch(arg -> Objects.equals(s2.toUpperCase(), arg.getProfile().getName().toUpperCase()))) {
               if (this.content.getValue().startsWith("/")) {
                  mc.getNetworkHandler().sendChatCommand(this.content.getValue().substring(1).replace("$player", s2));
               } else {
                  ClientPlayNetworkHandler networkHandler = mc.getNetworkHandler();
                  String value = this.content.getValue();
                  String s3 = "$player";
                  networkHandler.sendChatMessage(value.replace(s3, s2));
               }
            }
         }
      }
   }

   @EventHandler
   public void onMousePress(MousePressEvent event) {
      if (this.middleClick.getValue()) {
         if (event.getButton() == 2) {
            if (mc.targetedEntity != null) {
               if (mc.targetedEntity instanceof PlayerEntity player2) {
                  String name2 = player2.getGameProfile().getName();
                  if (GGBoyClient.friendManager.isFriend(name2)) {
                     GGBoyClient.friendManager.removeFriend(name2);
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           "Successfully removed " + ChatColors.getPrimaryColor() + name2 + ChatColors.getSecondaryColor() + " from your friends list.",
                           "MCF",
                           this.getName()
                        );
                  } else {
                     GGBoyClient.friendManager.addFriend(name2);
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           "Successfully added " + ChatColors.getPrimaryColor() + name2 + ChatColors.getSecondaryColor() + " to your friends list.", "MCF", this.getName()
                        );
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onSettingChanged(SettingChangedEvent event) {
      if (event.getSetting().equals(this.friendlyFire)) {
         GGBoyClient.chatManager
            .sendWarning(
               ChatColors.getPrimaryColor()
                  + "Friendly fire"
                  + ChatColors.getSecondaryColor()
                  + " has been turned "
                  + (
                     this.friendlyFire.getValue()
                        ? Formatting.GREEN + "on" + Formatting.RESET + ". Friends will now be attacked."
                        : Formatting.RED + "off" + Formatting.RESET + ". Friends will now no longer be attacked."
                  )
            );
      }
   }
}
