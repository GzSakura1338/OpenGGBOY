package me.ggboy.modules.misc;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
public class AutoReconnect extends Module {
   public NumberSetting delay = new NumberSetting("Delay", "The amount of seconds that have to pass before reconnecting.", 5, 0, 20);

   @Override
   public String getSuffix() {
      return String.valueOf(this.delay.getValue().intValue());
   }

   public AutoReconnect() {
      super("AutoReconnect", "Automatically reconnects you to a server after a specified time period.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("自动重连");
   }
}
