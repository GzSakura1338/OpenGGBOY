package me.ggboy.modules.misc;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
public class FOVModifier extends Module {
   public NumberSetting fOV = new NumberSetting("FOV", "The FOV you want to use.", 120, 50, 150);
   public BooleanSetting items = new BooleanSetting("Items", "Modify items FOV as well.", false);

   public FOVModifier() {
      super("FOVModifier", "Gives you more customizability for the games FOV.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("视角调整");
   }

   @Override
   public String getSuffix() {
      return this.fOV.getValue().intValue() + "";
   }
}
