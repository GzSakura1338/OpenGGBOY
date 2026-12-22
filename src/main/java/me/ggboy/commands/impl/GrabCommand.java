package me.ggboy.commands.impl;

import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.render.color.ChatColors;
@CommandInfo(name = "grab", description = "Lets you copy various things to your clipboard.", syntax = "<ip|coords|name>")
public class GrabCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length == 1) {
         String s = strings[0];
         switch (s) {
            case "coords":
                  this.copyAndNotify("[" + (int)mc.player.getX() + ", " + (int)mc.player.getY() + ", " + (int)mc.player.getZ() + "]");
                  return;
               
            case "ip":
                  this.copyAndNotify(GGBoyClient.serverTracker.getServerAddress());
                  return;
               
            case "name":
                  this.copyAndNotify(mc.player.getName().getString());
                  return;
               
         }

         this.printSyntax();
      } else {
         this.printSyntax();
      }
   }

   private void copyAndNotify(Object obj) {
      mc.keyboard.setClipboard((String)obj);
      GGBoyClient.chatManager
         .sendTaggedMessage(
            "Successfully copied " + ChatColors.getPrimaryColor() + (String)obj + ChatColors.getSecondaryColor() + " to your clipboard.", this.getTag(), this.getName()
         );
   }
}
