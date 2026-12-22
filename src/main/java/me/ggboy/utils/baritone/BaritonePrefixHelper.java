package me.ggboy.utils.baritone;

import baritone.api.BaritoneAPI;
public class BaritonePrefixHelper {
   public static boolean enabled = false;

   private BaritonePrefixHelper() {
   }

   public static String getPrefix() {
      return enabled ? (String)BaritoneAPI.getSettings().prefix.value : "";
   }
}
