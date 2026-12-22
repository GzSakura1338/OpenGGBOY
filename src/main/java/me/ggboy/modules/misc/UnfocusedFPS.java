package me.ggboy.modules.misc;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
public class UnfocusedFPS extends Module {
   public NumberSetting limit = new NumberSetting("Limit", "The FPS limit that will be enforced once the game is out of focus.", 30, 10, 60);

   @Override
   public String getSuffix() {
      return String.valueOf(this.limit.getValue().intValue());
   }

   public UnfocusedFPS() {
      super("UnfocusedFPS", "Limits your FPS when the game window is out of focus.", ModuleCategory.MISCELLANEOUS);
   }
}
