package me.ggboy.modules.movement;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPostEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
public class Step extends Module {
   public ModeSetting mode = new ModeSetting("Mode", "The mode that will be used to climb over blocks.", "Vanilla", new String[]{"Vanilla", "NCP"});
   public NumberSetting height = new NumberSetting("Height", "The maximum height at which blocks can be climbed over.", 2.0F, 0.0F, 12.0F);
   public BooleanSetting useTimer = new BooleanSetting("UseTimer", "Uses timer to slow you down while climbing.", new ModeVisibility(this.mode, "NCP"), true);
   private boolean active = false;

   @Override
   public void onDisable() {
      float f = 1.0F;
      GGBoyClient.playerTracker.setTimerSpeed(f);
   }

   @EventHandler
   public void onPlayerTickPost(PlayerTickPostEvent event) {
      if (mc.player != null && mc.world != null) {
         if (Objects.equals("NCP".toUpperCase(), this.mode.getValue().toUpperCase())) {
            double d = mc.player.getY() - mc.player.prevY;
            if (!(d <= 0.75) && !(d > this.height.getValue().doubleValue())) {
               double[] doubles = this.getJumpHeightOffsets(d);
               if (doubles != null && doubles.length > 1) {
                  if (this.useTimer.getValue()) {
                     GGBoyClient.playerTracker.setTimerSpeed(1.0F / doubles.length);
                     this.active = true;
                  }

                  for (double d2 : doubles) {
                     mc.getNetworkHandler()
                        .sendPacket(
                           new PositionAndOnGround(
                              mc.player.prevX, mc.player.prevY + d2, mc.player.prevZ, false, mc.player.horizontalCollision
                           )
                        );
                  }
               }
            }
         }
      }
   }

   public Step() {
      super("Step", "Gives you the ability to instantly climb over a customizable amount of blocks.", ModuleCategory.MOVEMENT);
   }

   public double[] getJumpHeightOffsets(double d) {
      return switch ((int)(d * 10000.0)) {
         case 7500, 10000 -> new double[]{0.42, 0.753};
         case 8125, 8750 -> new double[]{0.39, 0.7};
         case 15000 -> new double[]{0.42, 0.75, 1.0, 1.16, 1.23, 1.2};
         case 20000 -> new double[]{0.42, 0.78, 0.63, 0.51, 0.9, 1.21, 1.45, 1.43};
         case 250000 -> new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869, 2.019, 1.907};
         default -> null;
      };
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.height.getValue().floatValue());
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.active) {
         GGBoyClient.playerTracker.setTimerSpeed(1.0F);
         this.active = false;
      }
   }
}
