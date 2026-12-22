package me.ggboy.modules.combat;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.GameJoinEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
public class Suicide extends Module {
   public BooleanSetting offhandOverride = new BooleanSetting("OffhandOverride", "Changes the target offhand item in order to make it easier to die.", true);
   public BooleanSetting deathDisable = new BooleanSetting("DeathDisable", "Disables the module once you have died.", true);
   public BooleanSetting loginDisable = new BooleanSetting("LoginDisable", "Disables the module when you logged in.", true);

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (this.deathDisable.getValue()) {
         if (event.getPlayer() == mc.player) {
            this.setEnabled(false);
         }
      }
   }

   @Override
   public void onEnable() {
      if (mc.player == null || mc.world == null) {
         this.setEnabled(false);
      }
   }

   @EventHandler
   public void onGameJoin(GameJoinEvent event) {
      if (this.loginDisable.getValue()) {
         this.setEnabled(false);
      }
   }

   public Suicide() {
      super("Suicide", "Makes all of the combat modules target you so that you die.", ModuleCategory.COMBAT);
      this.setDescription("自动自杀");
   }
}
