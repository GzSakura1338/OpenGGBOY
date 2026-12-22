package me.ggboy.modules.movement;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.mixins.accessors.FireworkRocketEntityAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.misc.BaritoneHelper;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class FireworkBoost extends Module {
   public NumberSetting speed = new NumberSetting("Speed", "The initial speed of the rocket.", 1.5F, 1.0F, 10.0F);
   public NumberSetting multiple = new NumberSetting("multiple ", "multiple .", 0.5F, 0.1F, 2.0F);
   public BooleanSetting accelerate = new BooleanSetting("Accelerate", "Whether or not to accelerate the rocket.", false);
   public NumberSetting accelSpeed = new NumberSetting("AccelSpeed", "The speed to accelerate the rocket at.", new BooleanVisibility(this.accelerate, true), 0.0F, 0.0F, 5.0F);
   public NumberSetting maxSpeed = new NumberSetting("MaxSpeed", "The initial speed of the rocket.", new BooleanVisibility(this.accelerate, true), 1.0F, 0.0F, 10.0F);
   private int boostTicks;
   private double currentBoost;

   public boolean isGlidingOrArmorFly() {
      return mc.player.isGliding()
         || ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
            && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue();
   }

   @Override
   public void onDisable() {
      this.currentBoost = 0.0;
   }

   @EventHandler(priority = -4)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld() && !mc.player.isInLava()) {
         if (!((BaritoneHelper)GGBoyClient.moduleManager.getModule(BaritoneHelper.class)).isEnabled()) {
            if (!mc.options.backKey.isPressed()
                  && !mc.options.leftKey.isPressed()
                  && !mc.options.rightKey.isPressed()
                  && !mc.options.sneakKey.isPressed()
               || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
               || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
               if (this.hasActiveFirework() && this.isGlidingOrArmorFly()) {
                  Vec3d vec;
                  if (mc.options.jumpKey.isPressed()) {
                     ClientPlayerEntity player = mc.player;
                     float f = mc.player.getYaw();
                     vec = player.getRotationVector(-80.0F, f);
                  } else {
                     vec = mc.player.getRotationVector();
                  }

                  Vec3d vec2 = vec;
                  Vec3d velocity = mc.player.getVelocity();
                  if (this.accelerate.getValue()) {
                     this.currentBoost = this.currentBoost + this.accelSpeed.getValue().doubleValue() * this.boostTicks;
                     if (this.currentBoost < this.maxSpeed.getValue().doubleValue()) {
                        this.boostTicks++;
                     } else {
                        this.currentBoost = MathHelper.clamp(this.currentBoost, 0.0, this.maxSpeed.getValue().doubleValue());
                     }
                  } else {
                     this.currentBoost = this.speed.getValue().doubleValue();
                  }

                  ClientPlayerEntity player2 = mc.player;
                  Vec3d vec3 = velocity.add(
                     vec2.x * 0.1 + (vec2.x * this.currentBoost - velocity.x) * this.multiple.getValue().floatValue(),
                     vec2.y * 0.1 + (vec2.y * this.currentBoost - velocity.y) * this.multiple.getValue().floatValue(),
                     vec2.z * 0.1 + (vec2.z * this.currentBoost - velocity.z) * this.multiple.getValue().floatValue()
                  );
                  player2.setVelocity(vec3);
               } else {
                  this.currentBoost = 0.0;
               }
            }
         }
      }
   }

   public FireworkBoost() {
      super("FireworkBoost", "烟花加速", ModuleCategory.MOVEMENT);
      this.setDescription("烟花加速");
   }

   private boolean hasActiveFirework() {
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof FireworkRocketEntity arg && ((FireworkRocketEntityAccessor)arg).hookWasShotByEntity() && ((FireworkRocketEntityAccessor)arg).hookGetShooter() == mc.player) {
            return true;
         }
      }

      return false;
   }
}
