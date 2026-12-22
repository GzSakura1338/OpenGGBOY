package me.ggboy.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.impl.PlayerTravelEvent;
import me.ggboy.events.impl.PlayerTravelPostEvent;
import me.ggboy.modules.movement.KeepSprint;
import me.ggboy.modules.movement.SafeWalk;
import me.ggboy.modules.movement.Speed;
import me.ggboy.modules.movement.Velocity;
import me.ggboy.modules.player.Reach;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntity implements MinecraftAccess {
   @Shadow
   @Override
   public abstract void remove(RemovalReason removalReason);

   protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
      super(entityType, world);
   }

   @ModifyReturnValue(method = "isPushedByFluids", at = @At("RETURN"))
   private boolean isPushedByFluids(boolean original) {
      return ((Object) this) == mc.player
            && ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).isEnabled()
            && ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).noWaterPush.getValue()
         ? false
         : original;
   }

   @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;setSprinting(Z)V", shift = Shift.AFTER))
   private void attack(CallbackInfo callbackInfo) {
      if (((KeepSprint)GGBoyClient.moduleManager.getModule(KeepSprint.class)).isEnabled()) {
         float multiplier = 0.6F + 0.4F * ((KeepSprint)GGBoyClient.moduleManager.getModule(KeepSprint.class)).motion.getValue().floatValue();
         mc.player
            .setVelocity(
               mc.player.getVelocity().x / 0.6 * multiplier, mc.player.getVelocity().y, mc.player.getVelocity().z / 0.6 * multiplier
            );
         mc.player.setSprinting(true);
      }
   }

   @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
   private void travel(Vec3d movementInput, CallbackInfo info) {
      if (((Object) this) == mc.player) {
         PlayerTravelEvent event = new PlayerTravelEvent(movementInput);
         GGBoyClient.EVENT_BUS.post(event);
         if (event.isCancelled()) {
            this.move(MovementType.SELF, this.getVelocity());
            info.cancel();
         }
      }
   }

   @Inject(method = "travel", at = @At("RETURN"))
   private void travelPost(Vec3d movementInput, CallbackInfo ci) {
      if (((Object) this) == mc.player) {
         PlayerTravelPostEvent event = new PlayerTravelPostEvent(movementInput);
         GGBoyClient.EVENT_BUS.post(event);
      }
   }

   @Inject(method = "getBlockInteractionRange", at = @At("HEAD"), cancellable = true)
   private void getBlockInteractionRange(CallbackInfoReturnable<Double> info) {
      if (((Reach)GGBoyClient.moduleManager.getModule(Reach.class)).isEnabled()) {
         info.setReturnValue(((Reach)GGBoyClient.moduleManager.getModule(Reach.class)).amount.getValue().doubleValue());
      }
   }

   @Inject(method = "getEntityInteractionRange", at = @At("HEAD"), cancellable = true)
   private void getEntityInteractionRange(CallbackInfoReturnable<Double> info) {
      if (((Reach)GGBoyClient.moduleManager.getModule(Reach.class)).isEnabled()) {
         info.setReturnValue(((Reach)GGBoyClient.moduleManager.getModule(Reach.class)).amount.getValue().doubleValue());
      }
   }

   @Inject(method = "clipAtLedge", at = @At("HEAD"), cancellable = true)
   private void clipAtLedge(CallbackInfoReturnable<Boolean> info) {
      if (((SafeWalk)GGBoyClient.moduleManager.getModule(SafeWalk.class)).isEnabled()) {
         info.setReturnValue(true);
      }
   }

   @Inject(method = "getMovementSpeed", at = @At("HEAD"), cancellable = true)
   private void getMovementSpeed(CallbackInfoReturnable<Float> info) {
      if (((Speed)GGBoyClient.moduleManager.getModule(Speed.class)).isEnabled()
         && ((Speed)GGBoyClient.moduleManager.getModule(Speed.class)).mode.getValue().equalsIgnoreCase("Vanilla")) {
         info.setReturnValue(((Speed)GGBoyClient.moduleManager.getModule(Speed.class)).vanillaSpeed.getValue().floatValue());
      }
   }
}
