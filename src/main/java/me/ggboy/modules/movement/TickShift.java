package me.ggboy.modules.movement;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.EntityInfoUtils;
import me.ggboy.utils.world.DistanceUnit;
import net.minecraft.util.Formatting;
public class TickShift extends Module {
   public NumberSetting maxTicks = new NumberSetting("MaxTicks", "The maximum amount of ticks that the boost will be charging for.", 1, 1, 40);
   public NumberSetting delay = new NumberSetting("Delay", "The delay between each tick.", 4, 1, 10);
   public NumberSetting speed = new NumberSetting("Speed", "The speed of charging each tick.", 2.0F, 1.0F, 10.0F);
   public int chargeTicks = 0;
   public int delayTicks = 0;

   public void resetCharge() {
      GGBoyClient.playerTracker.setTimerSpeed(1.0F);
      this.chargeTicks = 0;
      this.delayTicks = 0;
   }

   @Override
   public void onDisable() {
      if (!this.isOutOfWorld()) {
         this.resetCharge();
      }
   }

   @Override
   public void onEnable() {
      if (!this.isOutOfWorld()) {
         this.resetCharge();
      }
   }

   public TickShift() {
      super("TickShift", "Manipulates minecraft timer to give you a small speed boost.", ModuleCategory.MOVEMENT);
   }

   @Override
   public String getSuffix() {
      return (this.chargeTicks >= this.maxTicks.getValue().intValue() ? Formatting.GREEN + "" : "") + this.chargeTicks + Formatting.RESET;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         if (!(mc.player.fallDistance >= 5.0F)) {
            if ((mc.player.sidewaysSpeed != 0.0F || mc.player.forwardSpeed != 0.0F || mc.player.fallDistance != 0.0F)
               && !(EntityInfoUtils.getSpeed(mc.player, DistanceUnit.KILOMETERS) <= 5.0)) {
               if (this.chargeTicks > 0) {
                  if (!((Speed)GGBoyClient.moduleManager.getModule(Speed.class)).isEnabled() && !mc.options.jumpKey.isPressed()) {
                     GGBoyClient.playerTracker.setTimerSpeed(this.speed.getValue().floatValue());
                  }

                  this.chargeTicks--;
               } else {
                  this.resetCharge();
               }
            } else {
               GGBoyClient.playerTracker.setTimerSpeed(1.0F);
               if (this.delayTicks >= this.delay.getValue().intValue()) {
                  if (this.chargeTicks < this.maxTicks.getValue().intValue()) {
                     this.chargeTicks++;
                  }

                  this.delayTicks = 0;
               }

               this.delayTicks++;
            }
         }
      }
   }
}
