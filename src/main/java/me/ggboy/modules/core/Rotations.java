package me.ggboy.modules.core;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
public class Rotations extends Module {
   public BooleanSetting movementFix = new BooleanSetting("MovementFix", "Makes your movement in accordance with your yaw.", false);
   public BooleanSetting snapBack = new BooleanSetting("SnapBack", "Reverts rotations to previous values after rotating.", false);

   public Rotations() {
      super("Rotations", "Manages the client's rotation system.", ModuleCategory.CORE, true, false, false, 0);
   }
}
