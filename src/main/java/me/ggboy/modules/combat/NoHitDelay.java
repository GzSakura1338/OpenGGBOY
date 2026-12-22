package me.ggboy.modules.combat;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
public class NoHitDelay extends Module {
   public NoHitDelay() {
      super("NoHitDelay", "Removes the delay between multiple hits.", ModuleCategory.COMBAT);
      String s = "无攻击冷却";
      this.setDescription(s);
   }
}
