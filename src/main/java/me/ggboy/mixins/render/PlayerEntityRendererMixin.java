package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.SpearingAccess;
import me.ggboy.managers.RotationPacketSender;
import me.ggboy.modules.combat.SpearAura;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin extends LivingEntityRenderer<AbstractClientPlayerEntity, PlayerEntityRenderState, PlayerEntityModel> implements MinecraftAccess {
   @Unique
   private float yaw;
   @Unique
   private float prevYaw;
   @Unique
   private float bodyYaw;
   @Unique
   private float prevBodyYaw;
   @Unique
   private float headYaw;
   @Unique
   private float prevHeadYaw;
   @Unique
   private float pitch;
   @Unique
   private float prevPitch;

   public PlayerEntityRendererMixin(Context ctx, PlayerEntityModel model, float shadowRadius) {
      super(ctx, model, shadowRadius);
   }

   @Inject(
      method = "updateRenderState(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
      at = @At("RETURN")
   )
   private void updateRenderState$rotations(AbstractClientPlayerEntity player, PlayerEntityRenderState state, float f, CallbackInfo info) {
      if (player == mc.player && RotationPacketSender.ticksSinceUpdate < 10) {
         state.bodyYaw = RotationPacketSender.targetYaw;
         state.pitch = RotationPacketSender.targetPitch;
      }

      SpearingAccess access = (SpearingAccess)state;
      if (((SpearAura)GGBoyClient.moduleManager.getModule(SpearAura.class)).spearModel.getValue() && PlayerUtils.isUsingInventoryItem(player)) {
         Arm mainArm = player.getMainArm();
         access.setSpearingHand(player.getActiveHand() == Hand.MAIN_HAND ? mainArm : mainArm.getOpposite());
         access.setSpearingItem(player.getActiveItem());
      } else {
         access.setSpearingHand(null);
         access.setSpearingItem(null);
      }
   }

   @Inject(
      method = "Lnet/minecraft/client/render/entity/PlayerEntityRenderer;updateRenderState(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
      at = @At("HEAD")
   )
   private void onRenderHead(AbstractClientPlayerEntity player, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo ci) {
      if (player == mc.player) {
         this.yaw = player.getYaw();
         this.prevYaw = player.prevYaw;
         this.bodyYaw = player.bodyYaw;
         this.prevBodyYaw = player.prevBodyYaw;
         this.headYaw = player.headYaw;
         this.prevHeadYaw = player.prevHeadYaw;
         this.pitch = player.getPitch();
         this.prevPitch = player.prevPitch;
      }
   }

   @Inject(
      method = "Lnet/minecraft/client/render/entity/PlayerEntityRenderer;updateRenderState(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
      at = @At("TAIL")
   )
   private void onRenderTail(AbstractClientPlayerEntity player, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo ci) {
      if (player == mc.player) {
         if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
            && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
            && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).animation.getValue().equals("MOVE")) {
            player.setYaw(this.yaw);
            player.prevYaw = this.prevYaw;
            player.setBodyYaw(this.bodyYaw);
            player.prevBodyYaw = this.prevBodyYaw;
            player.setHeadYaw(this.headYaw);
            player.prevHeadYaw = this.prevHeadYaw;
            player.setPitch(this.pitch);
            player.prevPitch = this.prevPitch;
            float worldHeadYaw = playerEntityRenderState.bodyYaw + playerEntityRenderState.yawDegrees;
            MinecraftClient client = MinecraftClient.getInstance();
            playerEntityRenderState.pose = EntityPose.STANDING;
            playerEntityRenderState.isGliding = false;
            playerEntityRenderState.applyFlyingRotation = false;
            playerEntityRenderState.flyingRotation = 0.0F;
            playerEntityRenderState.glidingTicks = 0.0F;
            playerEntityRenderState.leaningPitch = 0.0F;
            playerEntityRenderState.bodyYaw = worldHeadYaw;
            playerEntityRenderState.yawDegrees = 0.0F;
            playerEntityRenderState.isInSneakingPose = client.options.sneakKey.isPressed() && !client.options.jumpKey.isPressed();
            if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).flight.getValue() && !PlayerUtils.isMoving()) {
               playerEntityRenderState.limbFrequency = 0.0F;
               playerEntityRenderState.limbAmplitudeMultiplier = 0.0F;
               playerEntityRenderState.limbAmplitudeInverse = 1.0F;
            } else {
               playerEntityRenderState.limbFrequency = (player.age + f) * 0.6F;
               playerEntityRenderState.limbAmplitudeMultiplier = 1.0F;
               playerEntityRenderState.limbAmplitudeInverse = 1.0F;
            }
         }
      }
   }

   @Inject(method = "setupTransforms*", at = @At("HEAD"), cancellable = true)
   public void setupTransforms(PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack, float f, float g, CallbackInfo ci) {
      if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
         && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
         && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).animation.getValue().equals("STATIC")
         && playerEntityRenderState.name.equals(mc.player.getName().getString())) {
         ci.cancel();
         float h = playerEntityRenderState.leaningPitch;
         float i = playerEntityRenderState.pitch;
         if (playerEntityRenderState.isGliding) {
            super.setupTransforms(playerEntityRenderState, matrixStack, f, g);
            float j = 0.0F;
            if (!playerEntityRenderState.usingRiptide) {
               matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(j * (-90.0F - i)));
            }

            if (playerEntityRenderState.applyFlyingRotation) {
               matrixStack.multiply(RotationAxis.POSITIVE_Y.rotation(playerEntityRenderState.flyingRotation));
            }
         } else if (h > 0.0F) {
            super.setupTransforms(playerEntityRenderState, matrixStack, f, g);
            float jx = playerEntityRenderState.touchingWater ? -90.0F - i : -90.0F;
            float k = MathHelper.lerp(h, 0.0F, jx);
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(k));
            if (playerEntityRenderState.isSwimming) {
               matrixStack.translate(0.0F, -1.0F, 0.3F);
            }
         } else {
            super.setupTransforms(playerEntityRenderState, matrixStack, f, g);
         }
      }
   }
}
