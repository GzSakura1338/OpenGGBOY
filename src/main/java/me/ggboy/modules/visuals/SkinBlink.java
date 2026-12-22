package me.ggboy.modules.visuals;

import java.util.Set;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.mixins.accessors.GameOptionsAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import net.minecraft.entity.player.PlayerModelPart;
public class SkinBlink extends Module {
   public NumberSetting speed = new NumberSetting("Speed", "表皮变换速度", 0.0F, 0.1F, 20.0F);
   public BooleanSetting random = new BooleanSetting("Random", "随机变换", false);
   private final Stopwatch stopwatch = new Stopwatch();

   @Override
   public void onDisable() {
      if (mc.options != null) {
         for (PlayerModelPart playerModelPart : PlayerModelPart.values()) {
            mc.options.setPlayerModelPart(playerModelPart, true);
            mc.options.sendClientSettings();
         }
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         Stopwatch stopwatch = this.stopwatch;
         double d = this.speed.getValue().floatValue() * 1000.0F;
         if (stopwatch.hasElapsedMillis(d)) {
            Set playerModelParts = ((GameOptionsAccessor)mc.options).getPlayerModelParts();

            for (PlayerModelPart playerModelPart : PlayerModelPart.values()) {
               if (playerModelPart != PlayerModelPart.CAPE) {
                  mc.options.setPlayerModelPart(playerModelPart, this.random.getValue() ? Math.random() < 0.5 : !playerModelParts.contains(playerModelPart));
                  mc.options.sendClientSettings();
               }
            }

            this.stopwatch.reset();
         }
      }
   }

   public SkinBlink() {
      super("SkinBlink", "皮肤闪动", ModuleCategory.VISUALS);
      this.setDescription("皮肤闪动");
   }
}
