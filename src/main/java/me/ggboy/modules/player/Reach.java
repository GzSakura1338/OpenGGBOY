package me.ggboy.modules.player;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
public class Reach extends Module {
   public NumberSetting amount = new NumberSetting("Amount", "The maximum distance at which you will be able to interact with blocks.", 6.0, 0.0, 8.0);

   public Reach() {
      super("Reach", "Allows you to modify the distance at which you can interact with blocks.", ModuleCategory.PLAYER);
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.amount.getValue().doubleValue());
   }
}
