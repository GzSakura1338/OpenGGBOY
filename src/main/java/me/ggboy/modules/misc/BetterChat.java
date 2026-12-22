package me.ggboy.modules.misc;

import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.StringSetting;
public class BetterChat extends Module {
   public BooleanSetting noIndicators = new BooleanSetting("NoIndicators", "Removes indicators from the chat.", false);
   public BooleanSetting keepHistory = new BooleanSetting("keepHistory", "不删除历史信息", true);
   public BooleanSetting nolimit = new BooleanSetting("nolimit", "聊天栏数量无上限", true);
   public NumberSetting offset = new NumberSetting("Offset", "The offset for the chat on the X axis.", 0, -100, 100);
   public BooleanSetting animation = new BooleanSetting("Animation", "Adds in an animation when adding new messages.", false);
   public NumberSetting delay = new NumberSetting("Delay", "The delay of the animation.", new BooleanVisibility(this.animation, true), 200, 0, 300);
   public NumberSetting textAlpha = new NumberSetting("TextAlpha", "The alpha of the chat text.", 255, 0, 255);
   public BooleanSetting timestamps = new BooleanSetting("Timestamps", "Adds timestamps to every chat message.", true);
   public StringSetting opening = new StringSetting("Opening", "The symbol that will be placed before the timestamp text.", new BooleanVisibility(this.timestamps, true), "<");
   public StringSetting closing = new StringSetting("Closing", "The symbol that will be placed after the timestamp text.", new BooleanVisibility(this.timestamps, true), ">");
   public ModeSetting background = new ModeSetting("Background", "The background mode for the chat.", "Default", new String[]{"Default", "Clear", "Custom"});
   public ColorSetting color = new ColorSetting(
      "Color", "The color of the chat background.", new ModeVisibility(this.background, "Custom"), new ColorValue(new java.awt.Color(0, 0, 0, 127), false, false)
   );
   private final Map map = new HashMap();

   public BetterChat() {
      super("BetterChat", "Improves the default minecraft chat.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("更好的聊天栏");
   }

   @Generated
   public Map getMap() {
      return this.map;
   }
}
