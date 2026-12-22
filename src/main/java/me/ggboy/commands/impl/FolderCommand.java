package me.ggboy.commands.impl;

import java.io.File;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import net.minecraft.util.Util;
@CommandInfo(name = "folder", description = "Opens the clients folder.")
public class FolderCommand extends Command {
   @Override
   public void execute(String[] strings) {
      File file = new File("GGBOY");
      if (file.exists()) {
         Util.getOperatingSystem().open(file);
      } else {
         GGBoyClient.chatManager.sendHelp("Could not find the client's configuration folder.");
      }
   }
}
