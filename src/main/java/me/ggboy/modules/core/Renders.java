package me.ggboy.modules.core;

import java.util.Objects;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
public class Renders extends Module {
   public ModeSetting mode = new ModeSetting("Mode", "The mode for the place render.", "Fade", new String[]{"Fade", "Shrink"});
   public NumberSetting duration = new NumberSetting("Duration", "The duration for the place render.", 300, 0, 1000);
   public ModeSetting renderMode = new ModeSetting(
      "RenderMode", "The rendering that will be applied to the blocks highlighted.", "Both", new String[]{"Fill", "Outline", "Both"}
   );
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color used for the fill rendering.", new ModeVisibility(this.renderMode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color used for the outline rendering.", new ModeVisibility(this.renderMode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );

   public Renders() {
      super("Renders", "Manages the client world renders.", ModuleCategory.CORE, true, false, false, 0);
   }

   public java.awt.Color resolveRenderColor(String s, java.awt.Color color2, float f) {
      return Objects.equals("Fade".toUpperCase(), s.toUpperCase()) ? ColorUtil.withAlpha(color2, (int)(color2.getAlpha() * f)) : color2;
   }
}
