package me.ggboy.commands.impl;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.modules.Module;
import me.ggboy.render.color.ChatColors;
import me.ggboy.settings.KeyCodes;
@CommandInfo(
   name = "bind",
   tag = "Bind",
   description = "Changes the toggle keybind of a module.",
   syntax = "<[module]> <[key]|reset> | <reset|list> ",
   aliases = {"b", "key", "keybind"}
)
public class BindCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length == 2) {
         Module module2 = GGBoyClient.moduleManager.getModuleByName(strings[0]);
         if (module2 == null) {
            GGBoyClient.chatManager.sendTaggedMessage("Could not find the module specified.", this.getTag(), this.getName());
            return;
         }

         if (Objects.equals("reset".toUpperCase(), strings[1].toUpperCase())) {
            module2.setBindKey(0);
            GGBoyClient.chatManager
               .sendTaggedMessage(
                  "Successfully reset the toggle keybind of the " + ChatColors.getPrimaryColor() + module2.getName() + ChatColors.getSecondaryColor() + " module.",
                  this.getTag(),
                  this.getName()
               );
         } else {
            module2.setBindKey(KeyCodes.getKeyCode(strings[1]));
            GGBoyClient.chatManager
               .sendTaggedMessage(
                  "Successfully bound the "
                     + ChatColors.getPrimaryColor()
                     + module2.getName()
                     + ChatColors.getSecondaryColor()
                     + " module to the "
                     + ChatColors.getPrimaryColor()
                     + KeyCodes.getKeyName(module2.getBindKey())
                     + ChatColors.getSecondaryColor()
                     + " key.",
                  this.getTag(),
                  this.getName()
               );
         }
      } else if (strings.length == 1) {
         String toLowerCase = strings[0].toLowerCase();
         switch (toLowerCase) {
            case "list":
                  List list2 = GGBoyClient.moduleManager.getList().stream().filter(arg -> ((Module) arg).getBindKey() != 0).toList();
                  if (list2.isEmpty()) {
                     GGBoyClient.chatManager.sendTaggedMessage("There are currently no bound modules.", this.getTag(), this.getName() + "-list");
                  } else {
                     StringBuilder sb = new StringBuilder();
                     int i = 0;
                     Iterator iterator = list2.iterator();

                     while (iterator.hasNext()) {
                        Module module3 = (Module)iterator.next();
                        i++;
                        StringBuilder sb2 = sb.append(ChatColors.getSecondaryColor());
                        String name2 = module3.getName();
                        sb2 = sb2.append(name2)
                           .append(ChatColors.getPrimaryColor())
                           .append(" [")
                           .append(ChatColors.getSecondaryColor())
                           .append(KeyCodes.getKeyName(module3.getBindKey()).toUpperCase())
                           .append(ChatColors.getPrimaryColor());
                        String s2 = "]";
                        sb2.append(s2).append(i == list2.size() ? "" : ", ");
                     }

                     GGBoyClient.chatManager
                        .sendMessage(
                           "Bound Modules "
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
               
            case "reset":
                  List list3 = GGBoyClient.moduleManager.getList();
                  Consumer consumer = arg -> ((Module) arg).bind.reset();
                  list3.forEach(consumer);
                  GGBoyClient.chatManager.sendTaggedMessage("Successfully reset every module's toggle keybind.", this.getTag(), this.getName());
                  return;
               
         }

         this.printSyntax();
      } else {
         this.printSyntax();
      }
   }
}
