package me.ggboy.managers;

import java.util.HashMap;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.KeyInputEvent;
import me.ggboy.events.impl.MousePressEvent;
import me.ggboy.render.color.ChatColors;
import me.ggboy.settings.KeyCodes;
public class MacroManager implements MinecraftAccess {
   private final HashMap<String, Integer> map = new HashMap<>();

   public MacroManager() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   public void putMacro(String s, int i) {
      this.map.put(s, i);
   }

   public void removeMacro(String s) {
      this.map.remove(s);
   }

   public void clearMacros() {
      this.map.clear();
   }

   @EventHandler
   public void onMousePress(MousePressEvent event) {
      if (mc.player != null && mc.world != null) {
         for (String s : this.map.keySet()) {
            int i = (Integer)this.map.get(s);
            if (i == -event.getButton() - 1) {
               if (s == null) {
                  GGBoyClient.chatManager
                     .sendError(
                        "An error happened while executing the " + ChatColors.getPrimaryColor() + KeyCodes.getKeyName(i) + ChatColors.getSecondaryColor() + " macro."
                     );
               } else if (s.startsWith("/")) {
                  mc.player.networkHandler.sendChatCommand(s.substring(1));
               } else {
                  mc.player.networkHandler.sendChatMessage(s);
               }
            }
         }
      }
   }

   public boolean hasMacro(String s) {
      return this.map.containsKey(s);
   }

   public int getMacroKey(String s) {
      return (Integer)this.map.get(s);
   }

   @EventHandler
   public void onKeyInput(KeyInputEvent event) {
      if (mc.player != null && mc.world != null) {
         for (String s : this.map.keySet()) {
            int i = (Integer)this.map.get(s);
            if (event.getKey() == i) {
               if (s == null) {
                  ChatManager chatManager = GGBoyClient.chatManager;
                  String s2 = "An error happened while executing the "
                     + ChatColors.getPrimaryColor()
                     + KeyCodes.getKeyName(i)
                     + ChatColors.getSecondaryColor()
                     + " macro.";
                  chatManager.sendError(s2);
               } else {
                  String[] strings = s.split(";");

                  for (String s3 : strings) {
                     if (s3.startsWith("/")) {
                        mc.player.networkHandler.sendChatCommand(s3.substring(1));
                     } else {
                        String prefix = GGBoyClient.commandManager.getPrefix();
                        if (!s3.startsWith(prefix)) {
                           mc.player.networkHandler.sendChatMessage(s3);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public String findMacroByKey(int i) {
      for (String s : this.map.keySet()) {
         if (i == (Integer)this.map.get(s)) {
            return s;
         }
      }

      return null;
   }

   public boolean hasMacroKey(int i) {
      return this.map.containsValue(i);
   }

   @Generated
   public HashMap getMap() {
      return this.map;
   }
}
