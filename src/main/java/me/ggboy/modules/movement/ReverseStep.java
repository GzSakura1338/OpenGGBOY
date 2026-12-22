package me.ggboy.modules.movement;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
public class ReverseStep extends Module {
   public NumberSetting height = new NumberSetting("Height", "The maximum height at which instant falling will be applied to.", 3.0, 0.0, 12.0);

   @Override
   public String getSuffix() {
      return String.valueOf(this.height.getValue().floatValue());
   }

   public ReverseStep() {
      super("ReverseStep", "Makes it so that you fall down instantly at a specified height.", ModuleCategory.MOVEMENT);
   }

   private boolean isAboveGround(double d) {
      for (double d2 = 0.0; d2 < d + 0.5; d2 += 0.01) {
         if (!mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, -d2, 0.0))) {
            return true;
         }
      }

      return false;
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (GGBoyClient.serverTracker.getMillisTimer().hasElapsed(300L)) {
         if (!mc.player.isRiding()
            && !mc.player.isGliding()
            && !mc.player.isHoldingOntoLadder()
            && !mc.player.isInLava()
            && !mc.player.isTouchingWater()
            && !mc.player.input.playerInput.jump()
            && !mc.player.input.playerInput.sneak()) {
            if (mc.player.isOnGround() && this.isAboveGround(this.height.getValue().doubleValue())) {
               mc.player.setVelocity(mc.player.getVelocity().getX(), -this.height.getValue().doubleValue(), mc.player.getVelocity().getZ());
            }
         }
      }
   }
}
