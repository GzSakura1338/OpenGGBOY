package me.ggboy.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.impl.ClientSetCurrentHandEvent;
import me.ggboy.events.impl.PlayerMoveEvent;
import me.ggboy.events.impl.PlayerRotationEvent;
import me.ggboy.events.impl.PlayerTickEndEvent;
import me.ggboy.events.impl.PlayerTickPostEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.PlayerTickablesEvent;
import me.ggboy.mixins.accessors.ClientPlayerEntityAccessor;
import me.ggboy.modules.combat.Criticals;
import me.ggboy.modules.combat.KillAura;
import me.ggboy.modules.core.AntiCheat;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.movement.InventoryControl;
import me.ggboy.modules.movement.NoSlow;
import me.ggboy.modules.movement.Velocity;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.ClientPlayerTickable;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.MovementType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin extends AbstractClientPlayerEntity {
   @Shadow
   @Final
   protected MinecraftClient client;
   @Shadow
   @Final
   public ClientPlayNetworkHandler networkHandler;
   @Shadow
   @Final
   private List<ClientPlayerTickable> tickables;
   @Shadow
   public Input input;
   @Shadow
   private boolean autoJumpEnabled;
   @Shadow
   private double lastX;
   @Shadow
   private double lastBaseY;
   @Shadow
   private double lastZ;
   @Shadow
   private float lastYaw;
   @Shadow
   private float lastPitch;
   @Shadow
   private boolean lastOnGround;
   @Shadow
   private boolean lastSneaking;
   @Shadow
   private boolean lastHorizontalCollision;
   @Shadow
   private int ticksSinceLastPositionPacketSent;
   @Unique
   private float preYaw;
   @Unique
   private float prePitch;
   @Unique
   private boolean rotation = false;

   public ClientPlayerEntityMixin(ClientWorld world, GameProfile profile) {
      super(world, profile);
   }

   @Shadow
   protected abstract void autoJump(float f2, float f3);

   @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;tick()V", shift = Shift.BEFORE))
   private void tick$BEFORE(CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new PlayerTickPreEvent());
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void tick$RETURN(CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new PlayerTickEndEvent());
   }

   @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;tick()V", shift = Shift.AFTER))
   private void tick$AFTER(CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new PlayerTickPostEvent());
   }

   @Inject(
      method = "tick",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/network/ClientPlayerEntity;tickables:Ljava/util/List;", shift = Shift.BEFORE)
   )
   private void tick$tickables(CallbackInfo ci) {
      GGBoyClient.EVENT_BUS.post(new PlayerTickablesEvent());
   }

   @Shadow
   protected abstract boolean isCamera();

   @Shadow
   private void sendSprintingPacket() {
   }

   @Unique
   private void rotation() {
      this.rotation = true;
      this.preYaw = this.getYaw();
      this.prePitch = this.getPitch();
      PlayerRotationEvent event = PlayerRotationEvent.create(this.getYaw(), this.getPitch());
      GGBoyClient.EVENT_BUS.post(event);
      this.setYaw(event.getYaw());
      this.setPitch(event.getPitch());
   }

   @Inject(method = "sendMovementPackets", at = @At("HEAD"), cancellable = true)
   private void sendMovementPackets(CallbackInfo info) {
      this.rotation();
      if (((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).isEnabled()
            && ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).packet.getValue()
         || ((KillAura)GGBoyClient.moduleManager.getModule(KillAura.class)).isEnabled()
            && ((KillAura)GGBoyClient.moduleManager.getModule(KillAura.class)).extraRange.getValue()) {
         double d = this.getX() - this.lastX;
         double e = this.getY() - this.lastBaseY;
         double f = this.getZ() - this.lastZ;
         double g = this.getYaw() - this.lastYaw;
         double h = this.getPitch() - this.lastPitch;
         boolean bl3 = g != 0.0 || h != 0.0;
         if (!(MathHelper.squaredMagnitude(d, e, f) > MathHelper.square(2.0E-4)) && this.ticksSinceLastPositionPacketSent >= 19 || bl3 || PlacementUtils.sneakActive) {
            if (PlacementUtils.sneakActive) {
               if (PlacementUtils.sneakTicks < ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).forceTime.getValue().intValue() * 20) {
                  PlacementUtils.sneakTicks++;
               } else {
                  PlacementUtils.sneakActive = false;
                  PlacementUtils.sneakTicks = 0;
               }
            }

            ((ClientPlayerEntityAccessor)this).setTicksSinceLastPositionPacketSent(50);
            ((ClientPlayerEntityAccessor)this).setLastYaw(999.0F);
            if (((KillAura)GGBoyClient.moduleManager.getModule(KillAura.class)).isEnabled()) {
               KillAura killAura = (KillAura)GGBoyClient.moduleManager.getModule(KillAura.class);
               if (KillAura.entity != null
                  && ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).setGround.getValue()
                  && !((Criticals)GGBoyClient.moduleManager.getModule(Criticals.class)).isEnabled()
                  && this.getVelocity().getX() == 0.0
                  && this.getVelocity().getZ() == 0.0
                  && !this.isGliding()
                  && (
                     !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                        || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
                  )
                  && !MinecraftAccess.mc.options.jumpKey.isPressed()) {
                  this.lastOnGround = true;
                  this.setOnGround(true);
                  this.lastHorizontalCollision = false;
                  this.horizontalCollision = false;
               }
            }
         }
      }
   }

   @Inject(method = "sendMovementPackets", at = @At("TAIL"))
   private void onSendMovementPacketsTail(CallbackInfo info) {
      if (this.rotation) {
         this.setYaw(this.preYaw);
         this.setPitch(this.prePitch);
         this.rotation = false;
      }
   }

   @ModifyExpressionValue(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
   private boolean tickMovement$isUsingItem(boolean original) {
      return ((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).isEnabled()
            && ((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).items.getValue()
            && !((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).shouldBypassGrimStrict()
         ? false
         : original;
   }

   @Inject(method = "move", at = @At("HEAD"), cancellable = true)
   private void move(MovementType movementType, Vec3d movement, CallbackInfo info) {
      PlayerMoveEvent event = new PlayerMoveEvent(movementType, movement);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         info.cancel();
         double prevX = this.getX();
         double prevZ = this.getZ();
         super.move(movementType, event.getMovement());
         this.autoJump((float)(this.getX() - prevX), (float)(this.getZ() - prevZ));
      }
   }

   @ModifyExpressionValue(method = "canStartSprinting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
   private boolean canStartSprinting$isUsingItem(boolean original) {
      NoSlow module = (NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class);
      return GGBoyClient.moduleManager != null && module.isEnabled() && module.items.getValue() ? false : original;
   }

   @Inject(method = "pushOutOfBlocks", at = @At("HEAD"), cancellable = true)
   private void pushOutOfBlocks(double x, double z, CallbackInfo info) {
      if (((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).isEnabled()
         && ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).noBlockPush.getValue()) {
         info.cancel();
      }
   }

   @Inject(method = "tickNausea", at = @At("HEAD"), cancellable = true)
   private void tickNausea(boolean fromPortalEffect, CallbackInfo info) {
      if (((InventoryControl)GGBoyClient.moduleManager.getModule(InventoryControl.class)).isEnabled()
         && ((InventoryControl)GGBoyClient.moduleManager.getModule(InventoryControl.class)).portals.getValue()) {
         info.cancel();
      }
   }

   @Inject(method = "setCurrentHand", at = @At("HEAD"))
   private void setCurrentHand(Hand hand, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new ClientSetCurrentHandEvent());
   }
}
