package me.ggboy.commands.impl;

import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
@CommandInfo(
   name = "say",
   description = "Sends a message through commands, allowing you to bypass the client's prefix and minecraft's command prefix.",
   syntax = "<[message]>"
)
public class SayCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length >= 1) {
         StringBuilder sb = new StringBuilder();
         int i = 0;

         for (String s2 : strings) {
            sb.append(s2).append(i + 1 == strings.length ? "" : " ");
            i++;
         }

         mc.getNetworkHandler().sendChatMessage(sb.toString());
      } else {
         this.printSyntax();
      }
   }
}
