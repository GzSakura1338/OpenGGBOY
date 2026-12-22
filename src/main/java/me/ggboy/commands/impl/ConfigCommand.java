package me.ggboy.commands.impl;

import java.io.IOException;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.managers.ChatManager;
import me.ggboy.render.color.ChatColors;
import me.ggboy.utils.misc.SoundFileUtils;
@CommandInfo(
   name = "config",
   tag = "Config",
   description = "Allows you to manage the client's configuration system.",
   syntax = "<load|save> <[name]> | <reload|save|current>"
)
public class ConfigCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length == 2) {
         String toLowerCase = strings[0].toLowerCase();
         switch (toLowerCase) {
            case "load":
                  if (!SoundFileUtils.fileExists("GGBOY/Configs/" + strings[1] + ".json")) {
                     GGBoyClient.chatManager.sendTaggedMessage("The specified configuration does not exist.", this.getTag(), this.getName());
                     return;
                  }

                  try {
                     GGBoyClient.configManager.loadConfig(strings[1]);
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           "Successfully loaded the " + ChatColors.getPrimaryColor() + strings[1] + ChatColors.getSecondaryColor() + " configuration.",
                           this.getTag(),
                           this.getName()
                        );
                  } catch (IOException e) {
                     ChatManager chatManager = GGBoyClient.chatManager;
                     String s2 = "Failed to load the " + ChatColors.getPrimaryColor() + strings[1] + ChatColors.getSecondaryColor() + " configuration.";
                     String name2 = this.getName();
                     String tag2 = this.getTag();
                     String s3 = s2;
                     chatManager.sendTaggedMessage(s3, tag2, name2);
                  }

                  return;
               
            case "save":
                  try {
                     GGBoyClient.configManager.saveConfig(strings[1]);
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           "Successfully saved the configuration to " + ChatColors.getPrimaryColor() + strings[1] + ".json" + ChatColors.getSecondaryColor() + ".",
                           this.getTag(),
                           this.getName()
                        );
                  } catch (IOException e2) {
                     GGBoyClient.chatManager
                        .sendTaggedMessage(
                           "Failed to save the " + ChatColors.getPrimaryColor() + strings[1] + ChatColors.getSecondaryColor() + " configuration.",
                           this.getTag(),
                           this.getName()
                        );
                  }

                  return;
               
         }

         this.printSyntax();
      } else if (strings.length == 1) {
         String toLowerCase2 = strings[0].toLowerCase();
         switch (toLowerCase2) {
            case "reload":
                  GGBoyClient.configManager.loadAll();
                  GGBoyClient.chatManager.sendTaggedMessage("Successfully reloaded the current configuration.", this.getTag(), this.getName());
                  return;
               
            case "save":
                  GGBoyClient.configManager.saveAll();
                  GGBoyClient.chatManager.sendTaggedMessage("Successfully saved the current configuration.", this.getTag(), this.getName());
                  return;
               
            case "current":
                  GGBoyClient.chatManager
                     .sendTaggedMessage(
                        "The client is currently using the "
                           + ChatColors.getPrimaryColor()
                           + GGBoyClient.configManager.getConfigName()
                           + ChatColors.getSecondaryColor()
                           + " configuration.",
                        this.getTag(),
                        this.getName()
                     );
                  return;
               
         }

         this.printSyntax();
      } else {
         this.printSyntax();
      }
   }
}
