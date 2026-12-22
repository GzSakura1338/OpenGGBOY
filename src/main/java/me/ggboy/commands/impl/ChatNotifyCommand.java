package me.ggboy.commands.impl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.managers.ChatManager;
import me.ggboy.modules.Module;
import me.ggboy.render.color.ChatColors;
@CommandInfo(
   name = "chatnotify",
   tag = "ChatNotify",
   description = "Manages the toggle notification status of the client's modules.",
   syntax = "<true|false|list|reset> | <[module]> <true|false|reset>"
)
public class ChatNotifyCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length == 2) {
         Module module2 = GGBoyClient.moduleManager.getModuleByName(strings[0]);
         if (module2 == null) {
            GGBoyClient.chatManager.sendTaggedMessage("Could not find the module specified.", this.getTag(), this.getName());
            return;
         }

         String s2 = strings[1];
         switch (s2) {
            case "true":
                  module2.chatNotify.setValue(true);
                  ChatManager chatManager = GGBoyClient.chatManager;
                  String s3 = "Successfully set the module's notification status to " + ChatColors.getPrimaryColor() + "true" + ChatColors.getSecondaryColor() + ".";
                  String name2 = this.getName();
                  String tag2 = this.getTag();
                  String s4 = s3;
                  chatManager.sendTaggedMessage(s4, tag2, name2);
                  return;
               
            case "false":
                  module2.chatNotify.setValue(false);
                  GGBoyClient.chatManager
                     .sendTaggedMessage(
                        "Successfully set the module's notification status to " + ChatColors.getPrimaryColor() + "false" + ChatColors.getSecondaryColor() + ".",
                        this.getTag(),
                        this.getName()
                     );
                  return;
               
            case "reset":
                  module2.chatNotify.setValue(module2.chatNotify.getDefaultValue());
                  GGBoyClient.chatManager
                     .sendTaggedMessage("Successfully set the module's notification status to it's default value.", this.getTag(), this.getName());
                  return;
               
         }

         this.printSyntax();
      } else if (strings.length == 1) {
         String s5 = strings[0];
         switch (s5) {
            case "list":
                  ArrayList list2 = new ArrayList(GGBoyClient.moduleManager.getList().stream().filter(arg -> ((Module) arg).chatNotify.getValue()).toList());
                  if (list2.isEmpty()) {
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           "There are currently no modules with their notification status set to "
                              + ChatColors.getPrimaryColor()
                              + "true"
                              + ChatColors.getSecondaryColor()
                              + ".",
                           this.getTag(),
                           this.getName() + "-list"
                        );
                  } else {
                     StringBuilder sb = new StringBuilder();
                     int i = 0;

                     for (Module module3 : (Iterable<Module>) (list2)) {
                        StringBuilder sb2 = sb.append(ChatColors.getSecondaryColor()).append(module3.getName());
                        String s6 = i + 1 == list2.size() ? "" : ", ";
                        sb2.append(s6);
                        i++;
                     }

                     GGBoyClient.chatManager
                        .sendMessage(
                           ChatColors.getSecondaryColor()
                              + "Notifiable Modules "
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
               
            case "true":
                  for (Module module4 : (Iterable<Module>) (GGBoyClient.moduleManager.getList())) {
                     module4.chatNotify.setValue(true);
                  }

                  GGBoyClient.chatManager
                     .sendTaggedMessage(
                        "Successfully set every module's notification status to " + ChatColors.getPrimaryColor() + "true" + ChatColors.getSecondaryColor() + ".",
                        this.getTag(),
                        this.getName()
                     );
                  return;
               
            case "false":
                  Iterator iterator = GGBoyClient.moduleManager.getList().iterator();

                  while (iterator.hasNext()) {
                     Module module5 = (Module)iterator.next();
                     module5.chatNotify.setValue(false);
                  }

                  GGBoyClient.chatManager
                     .sendTaggedMessage(
                        "Successfully set every module's notification status to " + ChatColors.getPrimaryColor() + "false" + ChatColors.getSecondaryColor() + ".",
                        this.getTag(),
                        this.getName()
                     );
                  return;
               
            case "reset":
                  Iterator iterator2 = GGBoyClient.moduleManager.getList().iterator();

                  while (iterator2.hasNext()) {
                     Module module6 = (Module)iterator2.next();
                     module6.chatNotify.setValue(module6.chatNotify.getDefaultValue());
                  }

                  GGBoyClient.chatManager
                     .sendTaggedMessage("Successfully set every module's notification status to it's default value.", this.getTag(), this.getName());
                  return;
               
         }

         this.printSyntax();
      } else {
         this.printSyntax();
      }
   }
}
