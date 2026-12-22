package me.ggboy.modules.visuals;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
public class NoInterpolation extends Module {
   public NoInterpolation() {
      super("NoInterpolation", "Removes entity movement smoothing and shows you accurate movement of entities.", ModuleCategory.VISUALS);
      this.setDescription("无插值渲染");
   }
}
