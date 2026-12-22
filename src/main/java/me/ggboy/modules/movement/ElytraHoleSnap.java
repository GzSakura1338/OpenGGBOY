package me.ggboy.modules.movement;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
public class ElytraHoleSnap extends Module {
   @Override
   public void onDisable() {
      mc.player.setFlag(7, false);
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         mc.player.setFlag(7, true);
      }
   }

   public ElytraHoleSnap() {
      super("ElytraHoleSnap", "飞行拉坑", ModuleCategory.MOVEMENT);
   }
}
