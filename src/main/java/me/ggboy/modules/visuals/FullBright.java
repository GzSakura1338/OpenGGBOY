package me.ggboy.modules.visuals;

import java.util.Objects;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.ModeSetting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
public class FullBright extends Module {
   public ModeSetting mode = new ModeSetting("Mode", "The way that will be used to change the game's brightness.", "Gamma", new String[]{"Gamma", "Potion"});

   @Override
   public String getSuffix() {
      return this.mode.getValue();
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         if (Objects.equals("Potion".toUpperCase(), this.mode.getValue().toUpperCase())) {
            if (mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
               mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
         }
      }
   }

   public FullBright() {
      super("FullBright", "Gives you the ability to clearly see even when in the dark.", ModuleCategory.VISUALS);
      this.setDescription("夜视");
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (Objects.equals("Potion".toUpperCase(), this.mode.getValue().toUpperCase())) {
         RegistryEntry NIGHT_VISION = StatusEffects.NIGHT_VISION;
         if (!mc.player.hasStatusEffect(NIGHT_VISION)) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1));
         }
      }
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         if (Objects.equals("Potion".toUpperCase(), this.mode.getValue().toUpperCase())) {
            if (!mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
               mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1));
            }
         }
      }
   }
}
