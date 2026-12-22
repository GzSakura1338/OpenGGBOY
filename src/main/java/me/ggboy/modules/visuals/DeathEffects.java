package me.ggboy.modules.visuals;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.ModeSetting;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.util.math.Vec3d;
public class DeathEffects extends Module {
   public ModeSetting mode = new ModeSetting("Mode", "The effect that will be rendered.", "Lightning", new String[]{"Lightning"});

   public DeathEffects() {
      super("DeathEffects", "Renders certain effects on players when they die.", ModuleCategory.VISUALS);
      this.setDescription("死亡特效");
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (this.mode.getValue().equals("Lightning")) {
         LightningEntity lightningEntity = new LightningEntity(EntityType.LIGHTNING_BOLT, mc.world);
         Vec3d pos = event.getPlayer().getPos();
         lightningEntity.setPosition(pos);
         lightningEntity.setId(-701);
         mc.world.addEntity(lightningEntity);
      }
   }
}
