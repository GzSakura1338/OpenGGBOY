package me.ggboy.commands.impl;

import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.managers.ChatManager;
import me.ggboy.modules.Module;
import me.ggboy.render.color.ChatColors;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.Setting;
import net.minecraft.util.Formatting;
@CommandInfo(
   name = "toggle",
   tag = "Toggle",
   description = "Toggles a specified module or a setting on and off.",
   syntax = "<[module]> | <[module]> <[setting]>",
   aliases = "t"
)
public class ToggleCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length != 1 && strings.length != 2) {
         this.printSyntax();
      } else {
         Module module2 = GGBoyClient.moduleManager.getModuleByName(strings[0]);
         if (module2 == null) {
            GGBoyClient.chatManager.sendTaggedMessage("Could not find the module specified.", this.getTag(), this.getName());
            return;
         }

         if (strings.length == 1) {
            if (module2.isAlwaysEnabled()) {
               GGBoyClient.chatManager.sendTaggedMessage("Cannot toggle a persistent module.", this.getTag(), this.getName());
               return;
            }

            module2.setEnabled(!module2.isEnabled(), false);
            GGBoyClient.chatManager
               .sendTaggedMessage(
                  ChatColors.getPrimaryColor()
                     + module2.getName()
                     + ChatColors.getSecondaryColor()
                     + " has been toggled "
                     + (module2.isEnabled() ? Formatting.GREEN + "on" : Formatting.RED + "off")
                     + ChatColors.getSecondaryColor()
                     + ".",
                  this.getTag(),
                  this.getName() + "-cmd-" + module2.getName()
               );
         }

         if (strings.length == 2) {
            Setting setting2 = module2.getSetting(strings[1]);
            if (setting2 == null) {
               GGBoyClient.chatManager.sendTaggedMessage("Could not find the setting specified.", this.getTag(), this.getName());
               return;
            }

            if (!(setting2 instanceof BooleanSetting booleanSetting)) {
               GGBoyClient.chatManager
                  .sendTaggedMessage(
                     "This command only works for " + ChatColors.getPrimaryColor() + "boolean" + ChatColors.getSecondaryColor() + " settings.",
                     this.getTag(),
                     this.getName()
                  );
               return;
            }

            booleanSetting.setValue(!booleanSetting.getValue());
            ChatManager chatManager = GGBoyClient.chatManager;
            String s = ChatColors.getPrimaryColor()
               + setting2.getId()
               + ChatColors.getSecondaryColor()
               + " has been toggled "
               + (booleanSetting.getValue() ? Formatting.GREEN + "on" : Formatting.RED + "off")
               + ChatColors.getSecondaryColor()
               + " for "
               + ChatColors.getPrimaryColor()
               + module2.getName()
               + ChatColors.getSecondaryColor()
               + ".";
            String s2 = this.getName() + "-cmd-" + module2.getName() + "-" + setting2.getId();
            String tag2 = this.getTag();
            String s3 = s;
            chatManager.sendTaggedMessage(s3, tag2, s2);
         }
      }
   }
}
