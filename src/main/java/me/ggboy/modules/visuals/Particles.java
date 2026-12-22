package me.ggboy.modules.visuals;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
public class Particles extends Module {
   public GroupSetting totem = new GroupSetting("Totem", "Totem粒子效果");
   public BooleanSetting totemEnable = new BooleanSetting("TotemEnable", "Enable", "启用Totem粒子效果", new GroupExpandedVisibility(this.totem), true);
   public ColorSetting color1 = new ColorSetting("Color1", "粒子颜色1", new GroupExpandedVisibility(this.totem), new ColorValue(new java.awt.Color(252, 49, 49, 255), false, false));
   public ColorSetting color2 = new ColorSetting("Color2", "粒子颜色2", new GroupExpandedVisibility(this.totem), new ColorValue(new java.awt.Color(255, 255, 255, 255), false, false));
   public NumberSetting times = new NumberSetting("Times", "粒子时间", new GroupExpandedVisibility(this.totem), 60.0F, 1.0F, 200.0F);
   public GroupSetting firework = new GroupSetting("Firework", "烟花粒子效果");
   public BooleanSetting fireWorkEnable = new BooleanSetting("FireWorkEnable", "Enable", "启用烟花粒子效果", new GroupExpandedVisibility(this.firework), true);
   public ColorSetting fireWorkColor = new ColorSetting(
      "FireWorkColor", "烟花颜色", new GroupExpandedVisibility(this.firework), new ColorValue(new java.awt.Color(184, 93, 245, 255), false, false)
   );
   public GroupSetting crit = new GroupSetting("Crit", "暴击粒子效果");
   public BooleanSetting critEnable = new BooleanSetting("CritEnable", "Enable", "暴击粒子效果", new GroupExpandedVisibility(this.crit), true);
   public NumberSetting critAge = new NumberSetting("CritAge", "粒子时间", new GroupExpandedVisibility(this.crit), 10, 1.0F, 40);
   public NumberSetting critSize = new NumberSetting("CritSize", "粒子数量", new GroupExpandedVisibility(this.crit), 16, 1.0F, 64);

   public Particles() {
      super("Particles", "粒子渲染", ModuleCategory.VISUALS);
      this.setDescription("粒子渲染");
   }
}
