package me.ggboy.modules.core;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
public class Menu extends Module {
   public GroupSetting mainMenu = new GroupSetting("MainMenu", "The category for settings related to the main menu.");
   public BooleanSetting mainMenu2 = new BooleanSetting(
      "MainMenu", "Enabled", "Replaces Minecraft's default main menu with a customizable one.", new GroupExpandedVisibility(this.mainMenu), true
   );
   public BooleanSetting custom = new BooleanSetting("Custom", "使用自定义资源包替换主界面背景", new BooleanVisibility(this.mainMenu2, true), false);
   public NumberSetting nums = new NumberSetting("nums", "图片数量", new BooleanVisibility(this.custom, true), 1, 1, 1000);
   public NumberSetting delay = new NumberSetting("delay", "帧数,越低帧数越高", new BooleanVisibility(this.custom, true), 1, 1, 10);

   public Menu() {
      super("Menu", "Replaces the default title screen with the client's custom main menu screen.", ModuleCategory.CORE, false, true, false, 0);
   }
}
