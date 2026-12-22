package me.ggboy.commands.client;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.ArrayList;
import me.ggboy.GGBoyClient;
import me.ggboy.commands.ClientCommand;
import me.ggboy.commands.args.FriendArgument;
import me.ggboy.commands.args.PlayerArgumentType;
import me.ggboy.commands.args.PlayerNameArgument;
import me.ggboy.managers.ChatManager;
import me.ggboy.managers.FriendManager;
import me.ggboy.modules.core.Friend;
import me.ggboy.render.color.ChatColors;
public class FriendClientCommand extends ClientCommand {
   public String getTag() {
      return "Friend";
   }

   @Override
   public void registerNodes(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(
         literal("add")
            .then(
               argument("player", PlayerArgumentType.getPlayerArgumentType())
                  .executes(
                     arg -> {
                        GameProfile profile = PlayerArgumentType.getPlayerEntry(arg).getProfile();
                        FriendManager friendManager = GGBoyClient.friendManager;
                        String name2 = profile.getName();
                        if (!friendManager.isFriend(name2)) {
                           if (((Friend)GGBoyClient.moduleManager.getModule(Friend.class)).friendMessage.getValue()) {
                              friendManager = GGBoyClient.friendManager;
                              String name3 = profile.getName();
                              friendManager.removeFriendNotify(name3);
                           }

                           GGBoyClient.friendManager.addFriend(profile.getName());
                           GGBoyClient.chatManager
                              .sendTaggedMessage(
                                 "Successfully added " + ChatColors.getPrimaryColor() + profile.getName() + ChatColors.getSecondaryColor() + " to your friends list.",
                                 this.getTag(),
                                 this.getName()
                              );
                        } else {
                           ChatManager chatManager = GGBoyClient.chatManager;
                           String s = ChatColors.getPrimaryColor() + profile.getName() + ChatColors.getSecondaryColor() + " is already on your friends list.";
                           String name4 = this.getName();
                           String tag = this.getTag();
                           String s2 = s;
                           chatManager.sendTaggedMessage(s2, tag, name4);
                        }

                        return 1;
                     }
                  )
            )
      );
      LiteralArgumentBuilder literalArgumentBuilder2 = literal("addName");
      RequiredArgumentBuilder requiredArgumentBuilder = argument("name", PlayerNameArgument.getPlayerNameArgument());
      Command command = arg -> {
         Object profile = (String)arg.getArgument("name", String.class);
         if (!GGBoyClient.friendManager.isFriend((String)profile)) {
            if (((Friend)GGBoyClient.moduleManager.getModule(Friend.class)).friendMessage.getValue()) {
               GGBoyClient.friendManager.removeFriendNotify((String)profile);
            }

            GGBoyClient.friendManager.addFriend((String)profile);
            GGBoyClient.chatManager
               .sendTaggedMessage(
                  "Successfully added " + ChatColors.getPrimaryColor() + profile + ChatColors.getSecondaryColor() + " to your friends list.",
                  this.getTag(),
                  this.getName()
               );
         } else {
            GGBoyClient.chatManager
               .sendTaggedMessage("" + ChatColors.getPrimaryColor() + profile + ChatColors.getSecondaryColor() + " is already on your friends list.", this.getTag(), this.getName());
         }

         return 1;
      };
      literalArgumentBuilder.then(literalArgumentBuilder2.then(requiredArgumentBuilder.executes(command)));
      literalArgumentBuilder.then(
         literal("remove")
            .then(
               argument("friend", FriendArgument.getFriendArgument())
                  .executes(
                     arg -> {
                        Object profile = (String)arg.getArgument("friend", String.class);
                        if (GGBoyClient.friendManager.isFriend((String)profile)) {
                           GGBoyClient.friendManager.removeFriend((String)profile);
                           GGBoyClient.chatManager
                              .sendTaggedMessage(
                                 "Successfully removed " + ChatColors.getPrimaryColor() + profile + ChatColors.getSecondaryColor() + " from your friends list.",
                                 this.getTag(),
                                 this.getName()
                              );
                        } else {
                           GGBoyClient.chatManager
                              .sendTaggedMessage(
                                 "" + ChatColors.getPrimaryColor() + profile + ChatColors.getSecondaryColor() + " is not on your friends list.", this.getTag(), this.getName()
                              );
                        }

                        return 1;
                     }
                  )
            )
      );
      literalArgumentBuilder.then(literal("list").executes(arg -> {
         ArrayList list2 = GGBoyClient.friendManager.getList();
         GGBoyClient.chatManager.sendTaggedMessagePlain("=============friends:" + list2.size() + "==============", this.getTag());
         list2.forEach(arg2 -> GGBoyClient.chatManager.sendTaggedMessagePlain(arg2 + "  ", this.getTag()));
         return 1;
      }));
   }

   public FriendClientCommand() {
      super("friends", "Manages friends.");
   }
}
