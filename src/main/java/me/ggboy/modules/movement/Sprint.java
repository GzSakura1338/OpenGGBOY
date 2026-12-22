package me.ggboy.modules.movement;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.EntityVelocityEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.mixins.accessors.ClientPlayerMovementAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.ElytraFlyMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.effect.StatusEffects;
public class Sprint extends Module {
   public ModeSetting mode = new ModeSetting("Mode", "The limits to when you can be sprinting.", "Rage", new String[]{"Legit", "Rage"});
   public BooleanSetting pauseOnWater = new BooleanSetting("PauseOnWater", "水中暂停", false);
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "", false);
   public BooleanSetting pauseOnlag = new BooleanSetting("PauseOnlag", "", false);
   public BooleanSetting groundOnly = new BooleanSetting("GroundOnly", "", false);
   public boolean pausedByLag = false;

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (mc.player != null) {
         if (!this.pauseOnUse.getValue()
            || !mc.player.isUsingItem()
               && (
                  !mc.options.useKey.isPressed()
                     || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                        && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
               )) {
            if (!this.groundOnly.getValue() || mc.player.isOnGround()) {
               if (!this.pauseOnlag.getValue() || !this.pausedByLag) {
                  if (this.canSprint()) {
                     mc.player.setSprinting(true);
                  }
               }
            }
         }
      }
   }

   public boolean canSprint() {
      if (!((ClientPlayerMovementAccessor)mc.player).invokeCanSprint()) {
         return false;
      } else if (!mc.player.isTouchingWater() || !this.pauseOnWater.getValue() && mc.player.isSubmergedInWater()) {
         if (mc.player.isSwimming() && !mc.player.isOnGround() && !mc.player.input.playerInput.sneak() && !mc.player.isTouchingWater()) {
            return false;
         } else {
            Class<FlyOnFirstTime> classValue = FlyOnFirstTime.class;
            if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()
               && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
               return false;
            } else if (((ElytraFly)GGBoyClient.moduleManager.getModule(ElytraFly.class)).isEnabled()
               && ((ElytraFly)GGBoyClient.moduleManager.getModule(ElytraFly.class)).mode.getValue().equals(ElytraFlyMode.Bounce.name())) {
               return false;
            } else if (Objects.equals("Rage".toUpperCase(), this.mode.getValue().toUpperCase())) {
               return mc.player.isSubmergedInWater()
                  ? mc.player.input.playerInput.forward()
                     || mc.player.input.playerInput.backward()
                     || mc.player.input.playerInput.left()
                     || mc.player.input.playerInput.right()
                  : mc.player.input.movementForward >= 0.8
                     || mc.player.input.movementForward <= -0.8
                     || mc.player.input.movementSideways >= 0.8
                     || mc.player.input.movementSideways <= -0.8;
            } else if (!((ClientPlayerMovementAccessor)mc.player).invokeIsWalking()) {
               return false;
            } else if (!mc.player.isUsingItem()
               || ((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).isEnabled()
                  && ((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).items.getValue()) {
               if (mc.player.hasStatusEffect(StatusEffects.BLINDNESS)) {
                  return false;
               } else if (mc.player.isGliding()) {
                  return false;
               } else {
                  return mc.player.horizontalCollision && !mc.player.collidedSoftly ? false : mc.player.input.hasForwardMovement();
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   @EventHandler
   public void onEntityVelocity(EntityVelocityEvent event) {
      if (this.pauseOnlag.getValue() && event.getEntity() == mc.player) {
         this.pausedByLag = true;
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         mc.player.setSprinting(false);
      }
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         mc.player.setSprinting(this.canSprint());
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      this.pausedByLag = false;
   }

   public Sprint() {
      super("Sprint", "Makes it so that you are always sprinting when possible.", ModuleCategory.MOVEMENT);
   }

   @Override
   public String getSuffix() {
      return this.mode.getValue();
   }
}
