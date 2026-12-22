package me.ggboy.modules.movement;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
public class NoJumpDelay extends Module {
   public NumberSetting ticks = new NumberSetting("Ticks", "The amount of ticks that have to be waited for before jumping again.", 1, 0, 20);

   @Override
   public String getSuffix() {
      return String.valueOf(this.ticks.getValue());
   }

   public NoJumpDelay() {
      super("NoJumpDelay", "Removes the delay that slows down your jumping.", ModuleCategory.MOVEMENT);
   }
}
