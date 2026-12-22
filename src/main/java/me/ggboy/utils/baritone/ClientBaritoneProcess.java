package me.ggboy.utils.baritone;

import baritone.api.BaritoneAPI;
import baritone.api.process.IBaritoneProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import me.ggboy.managers.BaritonePathManager;
public class ClientBaritoneProcess implements IBaritoneProcess {
   public final BaritonePathManager baritonePathManager;

   public void onLostControl() {
   }

   public double priority() {
      return 0.0;
   }

   public ClientBaritoneProcess(BaritonePathManager baritonePathManager) {
      this.baritonePathManager = baritonePathManager;
   }

   public boolean isTemporary() {
      return true;
   }

   public PathingCommand onTick(boolean flag, boolean flag2) {
      BaritoneAPI.getProvider().getPrimaryBaritone().getInputOverrideHandler().clearAllKeys();
      return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
   }

   public boolean isActive() {
      return this.baritonePathManager.initialized;
   }

   public String displayName0() {
      return "Meteor Client";
   }
}
