package me.ggboy.modules.visuals;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MathUtils;
import net.minecraft.client.render.RenderTickCounter;
public class MotionCamera extends Module {
   public BooleanSetting noFirstPerson = new BooleanSetting("noFirstPerson", "第一人称视角时关闭", true);
   public NumberSetting firstPersonSpeed = new NumberSetting("firstPersonSpeed", "第一人称视角时相机速度", new BooleanVisibility(this.noFirstPerson, false), 0.5F, 0.0F, 1.0F);
   public NumberSetting speed = new NumberSetting("speed", "相机速度", 0.5F, 0.0F, 1.0F);
   private double x;
   private double y;
   private double z;
   private double prevX;
   private double prevY;
   private double prevZ;

   public MotionCamera() {
      super("MotionCamera", "运动相机", ModuleCategory.VISUALS);
      this.setDescription("运动相机");
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (!this.isOutOfWorld()) {
         this.prevX = this.x;
         this.prevY = this.y;
         this.prevZ = this.z;
         double d = mc.options.getPerspective().isFirstPerson()
            ? this.firstPersonSpeed.getValue().doubleValue()
            : this.speed.getValue().doubleValue();
         this.x = this.smoothStep(this.x, mc.player.getX(), d);
         this.y = this.smoothStep(this.y, mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()), d);
         this.z = this.smoothStep(this.z, mc.player.getZ(), d);
      }
   }

   public double getInterpolatedX() {
      return MathUtils.lerp(this.prevX, this.x, mc.getRenderTickCounter().getTickDelta(true));
   }

   public double smoothStep(double d, double d2, double d3) {
      if (d3 >= 1.0) {
         return d2;
      } else if (d3 == 0.0) {
         return d;
      } else {
         double d4;
         double d5;
         if (d2 > d) {
            double d6 = Math.max(d2, d) - Math.min(d2, d);
            if (Math.abs(d6) <= 0.001) {
               return d2;
            }

            double d7 = d6 * d3;
            d4 = d;
            d5 = d7;
         } else {
            double d8 = Math.max(d2, d) - Math.min(d2, d);
            if (Math.abs(d8) <= 0.001) {
               return d2;
            }

            double d9 = d8 * d3;
            d4 = d;
            d5 = -d9;
         }

         return d4 + d5;
      }
   }

   public double getInterpolatedZ() {
      double d = this.prevZ;
      double d2 = this.z;
      RenderTickCounter renderTickCounter = mc.getRenderTickCounter();
      boolean flag = true;
      return MathUtils.lerp(d, d2, renderTickCounter.getTickDelta(flag));
   }

   @Override
   public void onEnable() {
      if (!this.isOutOfWorld()) {
         this.x = mc.player.getX();
         this.y = mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose());
         this.z = mc.player.getZ();
         this.prevX = this.x;
         this.prevY = this.y;
         this.prevZ = this.z;
      }
   }

   public boolean getShouldHideViewModel() {
      return this.isEnabled() && (!this.noFirstPerson.getValue() || !mc.options.getPerspective().isFirstPerson());
   }

   public double getInterpolatedY() {
      return MathUtils.lerp(this.prevY, this.y, mc.getRenderTickCounter().getTickDelta(true));
   }
}
