package me.ggboy.modules.movement;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
public class IceSpeed extends Module {
   public NumberSetting speed = new NumberSetting("Speed", "The speed that will be applied when walking on ice.", 0.8F, 0.0F, 1.0F);

   public IceSpeed() {
      super("IceSpeed", "Modifies your speed when walking on ice.", ModuleCategory.MOVEMENT);
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.speed.getValue().floatValue());
   }
}
