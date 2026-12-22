package me.ggboy.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.impl.EntityFallEvent;
import me.ggboy.events.impl.EntityMoveEvent;
import me.ggboy.events.impl.PushEntityEvent;
import me.ggboy.events.impl.SetPitchEvent;
import me.ggboy.events.impl.SetYawEvent;
import me.ggboy.events.impl.UpdateVelocityEvent;
import me.ggboy.modules.movement.NoSlow;
import me.ggboy.modules.movement.Velocity;
import me.ggboy.modules.player.RotationLock;
import me.ggboy.utils.player.BlinkPlayerEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(Entity.class)
public abstract class EntityMixin implements MinecraftAccess {
   @Shadow
   private World world;

   @Shadow
   public abstract boolean equals(Object obj);

   @Shadow
   public abstract boolean isLocalPlayerOrLogicalSideForUpdatingMovement();

   @Shadow
   protected abstract void fall(double d, boolean flag, BlockState state2, BlockPos pos);

   @Shadow
   public abstract BlockPos getLandingPos();

   @Shadow
   public abstract Vec3d adjustMovementForCollisions(Vec3d vec);

   @Shadow
   public abstract void remove(RemovalReason removalReason);

   @Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
   private void pushAwayFrom(Entity entity, CallbackInfo info) {
      PushEntityEvent pushEntityEvent = new PushEntityEvent((Entity)((Object) this), entity);
      GGBoyClient.EVENT_BUS.post(pushEntityEvent);
      if (pushEntityEvent.isCancelled()) {
         info.cancel();
      }
   }

   @ModifyExpressionValue(
      method = "updateMovementInFluid",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getVelocity()Lnet/minecraft/util/math/Vec3d;")
   )
   private Vec3d updateMovementInFluid(Vec3d vec3d) {
      return ((Object) this) == mc.player
            && ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).isEnabled()
            && ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).noWaterPush.getValue()
         ? new Vec3d(0.0, 0.0, 0.0)
         : vec3d;
   }

   @Inject(method = "updateVelocity", at = @At("HEAD"), cancellable = true)
   private void updateVelocity(float speed, Vec3d movementInput, CallbackInfo info) {
      if (((Object) this) == mc.player) {
         UpdateVelocityEvent event = new UpdateVelocityEvent(movementInput, speed);
         GGBoyClient.EVENT_BUS.post(event);
         if (event.isCancelled()) {
            info.cancel();
            mc.player.setVelocity(mc.player.getVelocity().add(event.getVec()));
         }
      }
   }

   @Inject(method = "getYaw*", at = @At("HEAD"), cancellable = true)
   private void getYaw(CallbackInfoReturnable<Float> info) {
      if (((RotationLock)GGBoyClient.moduleManager.getModule(RotationLock.class)).isEnabled()
         && (
            ((RotationLock)GGBoyClient.moduleManager.getModule(RotationLock.class)).mode.getValue().equals("Yaw")
               || ((RotationLock)GGBoyClient.moduleManager.getModule(RotationLock.class)).mode.getValue().equals("Both")
         )
         && ((Object) this) == mc.player) {
         info.setReturnValue(((RotationLock)GGBoyClient.moduleManager.getModule(RotationLock.class)).yaw.getValue().floatValue());
      }
   }

   @Inject(method = "getPitch*", at = @At("HEAD"), cancellable = true)
   private void getPitch(CallbackInfoReturnable<Float> info) {
      if (((RotationLock)GGBoyClient.moduleManager.getModule(RotationLock.class)).isEnabled()
         && (
            ((RotationLock)GGBoyClient.moduleManager.getModule(RotationLock.class)).mode.getValue().equals("Pitch")
               || ((RotationLock)GGBoyClient.moduleManager.getModule(RotationLock.class)).mode.getValue().equals("Both")
         )
         && ((Object) this) == mc.player) {
         info.setReturnValue(((RotationLock)GGBoyClient.moduleManager.getModule(RotationLock.class)).pitch.getValue().floatValue());
      }
   }

   @Inject(method = "setYaw", at = @At("HEAD"), cancellable = true)
   private void setYaw(float yaw, CallbackInfo info) {
      if (((Object) this) == mc.player) {
         GGBoyClient.EVENT_BUS.post(new SetYawEvent(yaw));
      }
   }

   @Inject(method = "setPitch", at = @At("HEAD"), cancellable = true)
   private void setPitch(float pitch, CallbackInfo info) {
      if (((Object) this) == mc.player) {
         GGBoyClient.EVENT_BUS.post(new SetPitchEvent(pitch));
      }
   }

   @ModifyExpressionValue(
      method = "getVelocityMultiplier",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;getBlock()Lnet/minecraft/block/Block;")
   )
   private Block getVelocityMultiplier(Block original) {
      return !((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).isEnabled()
            || (original != Blocks.SOUL_SAND || !((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).soulSand.getValue())
               && (original != Blocks.HONEY_BLOCK || !((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).honeyBlocks.getValue())
         ? original
         : Blocks.STONE;
   }

   @Inject(method = "move", at = @At("HEAD"))
   private void onMove(MovementType type, Vec3d movement, CallbackInfo info) {
      if (((Object) this) == mc.player) {
         GGBoyClient.EVENT_BUS.post(EntityMoveEvent.create(type, movement));
      }
   }

   @Inject(method = "move", at = @At("TAIL"))
   private void onMoveFall(MovementType type, Vec3d movement, CallbackInfo info) {
      if (((Object) this) == mc.player) {
         Vec3d vec3d = this.adjustMovementForCollisions(movement);
         BlockPos blockPos = this.getLandingPos();
         BlockState blockState = this.world.getBlockState(blockPos);
         if (this.isLocalPlayerOrLogicalSideForUpdatingMovement()) {
            this.fall(vec3d.y, mc.player.isOnGround(), blockState, blockPos);
         }
      }
   }

   @ModifyArgs(method = "pushAwayFrom(Lnet/minecraft/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V"))
   private void onPushAwayFrom(Args args, Entity entity) {
      if (entity instanceof BlinkPlayerEntity player && player.spawned) {
         args.set(0, 0.0);
         args.set(2, 0.0);
      }
   }

   @Inject(method = "Lnet/minecraft/entity/Entity;fall(DZLnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;)V", at = @At("RETURN"))
   private void onFall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition, CallbackInfo ci) {
      if (this.equals(mc.player)) {
         GGBoyClient.EVENT_BUS.post(EntityFallEvent.create(heightDifference, onGround, state, landedPosition));
      }
   }
}
