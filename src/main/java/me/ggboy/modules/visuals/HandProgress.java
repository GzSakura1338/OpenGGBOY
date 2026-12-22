package me.ggboy.modules.visuals;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
public class HandProgress extends Module {
   public BooleanSetting modifyMainhand = new BooleanSetting("ModifyMainhand", "Modifies the mainhand's progress.", true);
   public NumberSetting mainhandProgress = new NumberSetting(
      "MainhandProgress", "Progress", "The progress for the mainhand.", new BooleanVisibility(this.modifyMainhand, true), 1.0F, -1.0F, 1.0F
   );
   public BooleanSetting modifyOffhand = new BooleanSetting("ModifyOffhand", "Modifies the offhand's progress.", true);
   public NumberSetting offhandProgress = new NumberSetting(
      "OffhandProgress", "Progress", "The progress for the offhand.", new BooleanVisibility(this.modifyOffhand, true), 1.0F, -1.0F, 1.0F
   );
   public BooleanSetting staticEating = new BooleanSetting("StaticEating", "Cancel eating animation.", false);

   public HandProgress() {
      super("HandProgress", "Modifies the progress of the items that you're holding.", ModuleCategory.VISUALS);
      this.setDescription("手持进度");
   }
}
