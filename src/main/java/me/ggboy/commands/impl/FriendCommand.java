package me.ggboy.commands.impl;

import java.util.ArrayList;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.managers.ChatManager;
import me.ggboy.modules.core.Friend;
import me.ggboy.render.color.ChatColors;
import net.minecraft.util.StringIdentifiable;
@CommandInfo(
   name = "friend",
   tag = "Friend",
   description = "Allows you to manage the client's friend list.",
   syntax = "<add|del> <[player]> | <clear|list>",
   aliases = {"f", "friends"}
)
public class FriendCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length == 2) {
         String toLowerCase = strings[0].toLowerCase();
         switch (toLowerCase) {
            case "add":
                  if (!GGBoyClient.friendManager.isFriend(strings[1])) {
                     if (((Friend)GGBoyClient.moduleManager.getModule(Friend.class)).friendMessage.getValue()) {
                        GGBoyClient.friendManager.removeFriendNotify(strings[1]);
                     }

                     GGBoyClient.friendManager.addFriend(strings[1]);
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           "Successfully added " + ChatColors.getPrimaryColor() + strings[1] + ChatColors.getSecondaryColor() + " to your friends list.",
                           this.getTag(),
                           this.getName()
                        );
                  } else {
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           ChatColors.getPrimaryColor() + strings[1] + ChatColors.getSecondaryColor() + " is already on your friends list.", this.getTag(), this.getName()
                        );
                  }

                  return;
               
            case "del":
                  if (GGBoyClient.friendManager.isFriend(strings[1])) {
                     GGBoyClient.friendManager.removeFriend(strings[1]);
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           "Successfully removed " + ChatColors.getPrimaryColor() + strings[1] + ChatColors.getSecondaryColor() + " from your friends list.",
                           this.getTag(),
                           this.getName()
                        );
                  } else {
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           ChatColors.getPrimaryColor() + strings[1] + ChatColors.getSecondaryColor() + " is not on your friends list.", this.getTag(), this.getName()
                        );
                  }

                  return;
               
         }

         this.printSyntax();
      } else if (strings.length == 1) {
         String toLowerCase2 = strings[0].toLowerCase();
         switch (toLowerCase2) {
            case "list":
                  ArrayList list2 = GGBoyClient.friendManager.getList();
                  if (list2.isEmpty()) {
                     GGBoyClient.chatManager.addTaggedMessage("You currently have no friends.", this.getTag());
                  } else {
                     StringBuilder sb = new StringBuilder();
                     int i = 0;

                     for (String s2 : (Iterable<String>) (list2)) {
                        i++;
                        StringIdentifiable secondaryColor = ChatColors.getSecondaryColor();
                        sb.append(secondaryColor).append(s2).append(i == list2.size() ? "" : ", ");
                     }

                     GGBoyClient.chatManager
                        .sendMessage(
                           "Friends "
                              + ChatColors.getPrimaryColor()
                              + "["
                              + ChatColors.getSecondaryColor()
                              + list2.size()
                              + ChatColors.getPrimaryColor()
                              + "]: "
                              + ChatColors.getSecondaryColor()
                              + sb,
                           this.getName() + "-list"
                        );
                  }

                  return;
               
            case "clear":
                  GGBoyClient.friendManager.clearFriends();
                  ChatManager chatManager = GGBoyClient.chatManager;
                  String s3 = this.getName() + "-list";
                  String tag2 = this.getTag();
                  chatManager.sendTaggedMessage("Successfully cleared your friends list.", tag2, s3);
                  return;
               
         }

         this.printSyntax();
      } else {
         this.printSyntax();
      }
   }
}
