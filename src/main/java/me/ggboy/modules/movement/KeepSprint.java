package me.ggboy.modules.movement;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
public class KeepSprint extends Module {
   public NumberSetting motion = new NumberSetting("Motion", "The velocity that will be applied to your movement when attacking.", 1.0F, 0.0F, 1.0F);

   @Override
   public String getSuffix() {
      return String.valueOf(this.motion.getValue().doubleValue());
   }

   public KeepSprint() {
      super("KeepSprint", "Makes it so that you're sprinting even after attacking.", ModuleCategory.MOVEMENT);
   }
}
