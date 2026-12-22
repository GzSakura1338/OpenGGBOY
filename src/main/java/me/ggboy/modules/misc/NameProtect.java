package me.ggboy.modules.misc;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.StringSetting;
public class NameProtect extends Module {
   public StringSetting name = new StringSetting("Name", "The name to use as a replacement.", "Sydney");

   public NameProtect() {
      super("NameProtect", "Hides your current in game name.", ModuleCategory.MISCELLANEOUS);
      String s = "名称保护";
      this.setDescription(s);
   }
}
