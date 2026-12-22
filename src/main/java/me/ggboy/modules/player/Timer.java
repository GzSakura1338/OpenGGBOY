package me.ggboy.modules.player;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
public class Timer extends Module {
   public NumberSetting multiplier = new NumberSetting("Multiplier", "The multiplier that will be added to the game's speed.", 1.0F, 0.0F, 20.0F);

   @EventHandler(priority = Integer.MIN_VALUE)
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         GGBoyClient.playerTracker.setTimerSpeed(this.multiplier.getValue().floatValue());
      }
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.multiplier.getValue().floatValue());
   }

   @Override
   public void onDisable() {
      GGBoyClient.playerTracker.setTimerSpeed(1.0F);
   }

   @Override
   public void onEnable() {
      GGBoyClient.playerTracker.setTimerSpeed(this.multiplier.getValue().floatValue());
   }

   public Timer() {
      super("Timer", "Makes your game run at a faster tick speed.", ModuleCategory.PLAYER);
   }
}
