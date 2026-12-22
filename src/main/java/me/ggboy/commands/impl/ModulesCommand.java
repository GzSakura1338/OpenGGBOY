package me.ggboy.commands.impl;

import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.managers.ChatManager;
import me.ggboy.modules.Module;
import me.ggboy.render.color.ChatColors;
import net.minecraft.util.Formatting;
@CommandInfo(name = "modules", tag = "Modules", description = "Shows you a list of all of the client's modules and their toggle status.", aliases = "mods")
public class ModulesCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length == 0) {
         List list2 = GGBoyClient.moduleManager.getList();
         if (list2.isEmpty()) {
            GGBoyClient.chatManager.sendTaggedMessage("There are currently no registered modules.", this.getTag(), this.getName());
         } else {
            StringBuilder sb = new StringBuilder();
            int i = 0;

            for (Module module : (Iterable<Module>) (list2)) {
               i++;
               StringBuilder sb2 = sb.append(ChatColors.getSecondaryColor()).append(module.getName()).append(ChatColors.getPrimaryColor());
               String s2 = " [";
               sb2.append(s2)
                  .append(module.isEnabled() ? Formatting.GREEN + "ON" : Formatting.RED + "OFF")
                  .append(ChatColors.getPrimaryColor())
                  .append("]")
                  .append(i == list2.size() ? "" : ", ");
            }

            ChatManager chatManager = GGBoyClient.chatManager;
            String s3 = "Modules "
               + ChatColors.getPrimaryColor()
               + "["
               + ChatColors.getSecondaryColor()
               + list2.size()
               + ChatColors.getPrimaryColor()
               + "]: "
               + ChatColors.getSecondaryColor()
               + sb;
            String name2 = this.getName();
            String s4 = s3;
            chatManager.sendMessage(s4, name2);
         }
      } else {
         this.printSyntax();
      }
   }
}
