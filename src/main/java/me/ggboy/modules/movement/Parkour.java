package me.ggboy.modules.movement;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
public class Parkour extends Module {
   private boolean jumped = false;

   public Parkour() {
      super("Parkour", "Automatically jumps whenever you're at the edge of a block.", ModuleCategory.MOVEMENT);
      this.setDescription("边缘起跳");
   }

   @Override
   public void onDisable() {
      if (this.jumped) {
         mc.options.jumpKey.setPressed(false);
         this.jumped = false;
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         if (mc.player.isOnGround()
            && !mc.player.isSneaking()
            && mc.world.isSpaceEmpty(mc.player.getBoundingBox().offset(0.0, -0.5, 0.0).expand(-0.001, 0.0, -0.001))) {
            mc.options.jumpKey.setPressed(true);
            this.jumped = true;
         } else if (this.jumped) {
            this.jumped = false;
            mc.options.jumpKey.setPressed(false);
         }
      }
   }
}
