package me.ggboy.modules.visuals;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
public class AspectRatio extends Module {
   public NumberSetting ratio = new NumberSetting("Ratio", "The aspect ratio that will be applied to the game's rendering.", 1.78F, 0.0F, 5.0F);

   public AspectRatio() {
      super("AspectRatio", "Modifies the game's aspect ratio.", ModuleCategory.VISUALS);
      this.setDescription("屏幕比例修改");
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.ratio.getValue().floatValue());
   }
}
