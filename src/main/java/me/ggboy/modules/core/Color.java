package me.ggboy.modules.core;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
public class Color extends Module {
   public ColorSetting color = new ColorSetting(
      "Color", "The global color that is used in sync and in most of the elements.", new ColorValue(new java.awt.Color(130, 202, 255), false, false)
   );
   public GroupSetting rainbow = new GroupSetting("Rainbow", "The category containing all settings related to rainbow coloring.");
   public NumberSetting rainbowSpeed = new NumberSetting(
      "RainbowSpeed", "Speed", "The speed that rainbow colors will be cycling at.", new GroupExpandedVisibility(this.rainbow), 6L, 1L, 20L
   );
   public NumberSetting rainbowSaturation = new NumberSetting(
      "RainbowSaturation", "Saturation", "The saturation value of the rainbow color.", new GroupExpandedVisibility(this.rainbow), 100.0F, 0.0F, 100.0F
   );
   public NumberSetting rainbowBrightness = new NumberSetting(
      "RainbowBrightness", "Brightness", "The brightness value of the rainbow color.", new GroupExpandedVisibility(this.rainbow), 100.0F, 0.0F, 100.0F
   );

   public Color() {
      super("Color", "Manages the client's global color system.", ModuleCategory.CORE, true, false, false, 0);
   }
}
