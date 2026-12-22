package me.ggboy.commands.impl;

import java.util.Arrays;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.managers.ChatManager;
import me.ggboy.managers.MacroManager;
import me.ggboy.render.color.ChatColors;
import me.ggboy.settings.KeyCodes;
@CommandInfo(
   name = "macro",
   tag = "Macro",
   description = "Allows you to manage the client's macro system.",
   syntax = "add <[key]> <[message]> | remove <[key]> | <clear|list>"
)
public class MacroCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length >= 3) {
         if (Objects.equals("add".toUpperCase(), strings[0].toUpperCase())) {
            int i = KeyCodes.getKeyCode(strings[1]);
            if (i == 0) {
               ChatManager chatManager = GGBoyClient.chatManager;
               String tag2 = this.getTag();
               chatManager.addTaggedMessage("The keybind specified is not valid.", tag2);
               return;
            }

            StringBuilder sb = new StringBuilder();
            String[] strings2 = (String[])Arrays.copyOfRange(strings, 2, strings.length);
            int i2 = 0;

            for (String s2 : strings2) {
               i2++;
               sb.append(s2).append(i2 == strings2.length ? "" : " ");
            }

            MacroManager macroManager = GGBoyClient.macroManager;
            String s3 = sb.toString();
            macroManager.putMacro(s3, i);
            GGBoyClient.chatManager
               .sendTaggedMessage(
                  "Successfully added "
                     + ChatColors.getPrimaryColor()
                     + sb
                     + ChatColors.getSecondaryColor()
                     + " as a macro, bound to the "
                     + ChatColors.getPrimaryColor()
                     + KeyCodes.getKeyName(i)
                     + ChatColors.getSecondaryColor()
                     + " key.",
                  this.getTag(),
                  "command-" + this.getName()
               );
         } else {
            this.printSyntax();
         }
      } else if (strings.length == 2) {
         if (Objects.equals("remove".toUpperCase(), strings[0].toUpperCase())) {
            int i3 = KeyCodes.getKeyCode(strings[1]);
            if (i3 == 0) {
               GGBoyClient.chatManager.addTaggedMessage("The keybind specified is not valid.", this.getTag());
               return;
            }

            if (!GGBoyClient.macroManager.hasMacroKey(i3)) {
               GGBoyClient.chatManager
                  .sendTaggedMessage(
                     "There is no macro with the " + ChatColors.getPrimaryColor() + KeyCodes.getKeyName(i3) + ChatColors.getSecondaryColor() + " key.",
                     this.getTag(),
                     "command-" + this.getName()
                  );
            } else {
               ChatManager chatManager2 = GGBoyClient.chatManager;
               String s4 = "Successfully removed the "
                  + ChatColors.getPrimaryColor()
                  + GGBoyClient.macroManager.findMacroByKey(i3)
                  + ChatColors.getSecondaryColor()
                  + " macro.";
               String name2 = "command-" + this.getName();
               String tag3 = this.getTag();
               String s5 = s4;
               chatManager2.sendTaggedMessage(s5, tag3, name2);
               GGBoyClient.macroManager.removeMacro(GGBoyClient.macroManager.findMacroByKey(i3));
            }
         } else {
            this.printSyntax();
         }
      } else if (strings.length == 1) {
         if (Objects.equals("clear".toUpperCase(), strings[0].toUpperCase())) {
            GGBoyClient.macroManager.clearMacros();
            GGBoyClient.chatManager.sendTaggedMessage("Successfully removed all macros.", this.getTag(), "command-" + this.getName());
         } else if (Objects.equals("list".toUpperCase(), strings[0].toUpperCase())) {
            if (GGBoyClient.macroManager.getMap().isEmpty()) {
               GGBoyClient.chatManager.sendTaggedMessage("There are currently no macros added.", this.getTag(), "command-" + this.getName() + "-list");
            } else {
               StringBuilder sb2 = new StringBuilder();
               int i4 = 0;

               for (String s6 : (Iterable<String>) (GGBoyClient.macroManager.getMap().keySet())) {
                  i4++;
                  int i5 = GGBoyClient.macroManager.getMacroKey(s6);
                  StringBuilder sb3 = sb2.append(ChatColors.getSecondaryColor())
                     .append(s6)
                     .append(ChatColors.getPrimaryColor())
                     .append(" [")
                     .append(ChatColors.getSecondaryColor());
                  String s7 = KeyCodes.getKeyName(i5);
                  sb3.append(s7)
                     .append(ChatColors.getPrimaryColor())
                     .append("]")
                     .append(ChatColors.getSecondaryColor())
                     .append(i4 == GGBoyClient.macroManager.getMap().size() ? "" : ", ");
               }

               GGBoyClient.chatManager
                  .sendMessage(
                     "Macros "
                        + ChatColors.getPrimaryColor()
                        + "["
                        + ChatColors.getSecondaryColor()
                        + GGBoyClient.macroManager.getMap().size()
                        + ChatColors.getPrimaryColor()
                        + "]: "
                        + ChatColors.getSecondaryColor()
                        + sb2,
                     "command-" + this.getName() + "-list"
                  );
            }
         } else {
            this.printSyntax();
         }
      } else {
         this.printSyntax();
      }
   }
}
