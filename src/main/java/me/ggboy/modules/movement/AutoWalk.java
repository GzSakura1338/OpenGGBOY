package me.ggboy.modules.movement;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
public class AutoWalk extends Module {
   @Override
   public void onDisable() {
      if (mc.player != null && mc.world != null) {
         mc.options.forwardKey.setPressed(false);
      }
   }

   public AutoWalk() {
      super("AutoWalk", "Automatically walks at all times.", ModuleCategory.MOVEMENT);
      this.setDescription("自动行走");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         mc.options.forwardKey.setPressed(true);
      }
   }
}
