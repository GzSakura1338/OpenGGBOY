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
import me.ggboy.settings.BooleanSetting;
@CommandInfo(
   name = "drawn",
   tag = "Drawn",
   description = "Manages the modules that will be shown on the HUD's module list.",
   syntax = "<true|false|list|reset> | <[module]> <true|false|reset>"
)
public class DrawnCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length == 2) {
         String s2 = strings[0];
         Module module2 = GGBoyClient.moduleManager.getModuleByName(s2);
         if (module2 == null) {
            GGBoyClient.chatManager.sendTaggedMessage("Could not find the module specified.", this.getTag(), this.getName());
            return;
         }

         String s3 = strings[1];
         switch (s3) {
            case "true":
                  module2.drawn.setValue(true);
                  GGBoyClient.chatManager
                     .sendTaggedMessage(
                        "Successfully set the module's drawn status to " + ChatColors.getPrimaryColor() + "true" + ChatColors.getSecondaryColor() + ".",
                        this.getTag(),
                        this.getName()
                     );
                  return;
               
            case "false":
                  module2.drawn.setValue(false);
                  GGBoyClient.chatManager
                     .sendTaggedMessage(
                        "Successfully set the module's drawn status to " + ChatColors.getPrimaryColor() + "false" + ChatColors.getSecondaryColor() + ".",
                        this.getTag(),
                        this.getName()
                     );
                  return;
               
            case "reset":
                  module2.drawn.setValue(module2.drawn.getDefaultValue());
                  GGBoyClient.chatManager.sendTaggedMessage("Successfully set the module's drawn status to it's default value.", this.getTag(), this.getName());
                  return;
               
         }

         this.printSyntax();
      } else if (strings.length == 1) {
         String s4 = strings[0];
         switch (s4) {
            case "list":
                  ArrayList list2 = new ArrayList(GGBoyClient.moduleManager.getList().stream().filter(arg -> ((Module) arg).drawn.getValue()).toList());
                  if (list2.isEmpty()) {
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           "There are currently no modules with their drawn status set to " + ChatColors.getPrimaryColor() + "true" + ChatColors.getSecondaryColor() + ".",
                           this.getTag(),
                           this.getName() + "-list"
                        );
                  } else {
                     StringBuilder sb = new StringBuilder();
                     int i = 0;

                     for (Module module3 : (Iterable<Module>) (list2)) {
                        StringBuilder sb2 = sb.append(ChatColors.getSecondaryColor());
                        String name2 = module3.getName();
                        sb2.append(name2).append(i + 1 == list2.size() ? "" : ", ");
                        i++;
                     }

                     GGBoyClient.chatManager
                        .sendMessage(
                           ChatColors.getSecondaryColor()
                              + "Drawn Modules "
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
                     module4.drawn.setValue(true);
                  }

                  GGBoyClient.chatManager
                     .sendTaggedMessage(
                        "Successfully set every module's drawn status to " + ChatColors.getPrimaryColor() + "true" + ChatColors.getSecondaryColor() + ".",
                        this.getTag(),
                        this.getName()
                     );
                  return;
               
            case "false":
                  for (Module module5 : (Iterable<Module>) (GGBoyClient.moduleManager.getList())) {
                     module5.drawn.setValue(false);
                  }

                  ChatManager chatManager = GGBoyClient.chatManager;
                  String s5 = "Successfully set every module's drawn status to " + ChatColors.getPrimaryColor() + "false" + ChatColors.getSecondaryColor() + ".";
                  String name3 = this.getName();
                  String tag2 = this.getTag();
                  String s6 = s5;
                  chatManager.sendTaggedMessage(s6, tag2, name3);
                  return;
               
            case "reset":
                  Iterator iterator = GGBoyClient.moduleManager.getList().iterator();

                  while (iterator.hasNext()) {
                     Module module6 = (Module)iterator.next();
                     BooleanSetting drawn2 = module6.drawn;
                     boolean flag = module6.drawn.getDefaultValue();
                     drawn2.setValue(flag);
                  }

                  GGBoyClient.chatManager.sendTaggedMessage("Successfully set every module's drawn status to it's default value.", this.getTag(), this.getName());
                  return;
               
         }

         this.printSyntax();
      } else {
         this.printSyntax();
      }
   }
}
