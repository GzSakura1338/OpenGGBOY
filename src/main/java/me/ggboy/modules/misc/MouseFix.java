package me.ggboy.modules.misc;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
public class MouseFix extends Module {
   public BooleanSetting customDebounce = new BooleanSetting("CustomDebounce", "Implements a custom debounce timer on mouse inputs.", true);

   public MouseFix() {
      super("MouseFix", "Fixes multiple mouse issues.", ModuleCategory.MISCELLANEOUS);
   }
}
