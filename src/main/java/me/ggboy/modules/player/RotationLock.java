package me.ggboy.modules.player;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
public class RotationLock extends Module {
   public ModeSetting mode = new ModeSetting("Mode", "Whether the pitch or yaw will be locked.", "Both", new String[]{"Yaw", "Pitch", "Both"});
   public NumberSetting yaw = new NumberSetting("Yaw", "The degrees at which your yaw will be locked.", new ModeVisibility(this.mode, "Yaw", "Both"), 0.0F, -180.0F, 180.0F);
   public NumberSetting pitch = new NumberSetting(
      "Pitch", "The degrees at which your pitch will be locked.", new ModeVisibility(this.mode, "Pitch", "Both"), 0.0F, -90.0F, 90.0F
   );

   @Override
   public String getSuffix() {
      return this.yaw.getValue().floatValue() + ", " + this.pitch.getValue().floatValue();
   }

   public RotationLock() {
      super("RotationLock", "Locks your rotation to a certain yaw and pitch.", ModuleCategory.PLAYER);
      this.setDescription("视角锁定");
   }
}
