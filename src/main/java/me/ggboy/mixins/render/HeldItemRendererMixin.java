package me.ggboy.mixins.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.HeldItemVertexConsumerEvent;
import me.ggboy.events.impl.RenderFirstPersonItemEvent;
import me.ggboy.events.impl.RenderHeldArmEvent;
import me.ggboy.events.impl.RenderHeldItemEndEvent;
import me.ggboy.modules.combat.SpearAura;
import me.ggboy.modules.visuals.HandProgress;
import me.ggboy.render.anim.KineticAnimations;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.item.consume.UseAction;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value = HeldItemRenderer.class, priority = 999)
public abstract class HeldItemRendererMixin {
   @Shadow
   private ItemStack offHand;
   @Shadow
   @Final
   private MinecraftClient client;

   @Shadow
   protected abstract void renderArmHoldingItem(MatrixStack matrices2, VertexConsumerProvider vertexConsumers2, int i2, float f2, float f3, Arm arm2);

   @Shadow
   protected abstract void renderMapInBothHands(MatrixStack matrices2, VertexConsumerProvider vertexConsumers2, int i2, float f2, float f3, float f4);

   @Shadow
   protected abstract void renderMapInOneHand(MatrixStack matrices2, VertexConsumerProvider vertexConsumers2, int i2, float f2, Arm arm2, float f3, ItemStack stack2);

   @Shadow
   protected abstract void applyEquipOffset(MatrixStack matrices2, Arm arm2, float f2);

   @Shadow
   protected abstract void applySwingOffset(MatrixStack matrices2, Arm arm2, float f2);

   @Shadow
   public abstract void renderItem(
      LivingEntity entity2, ItemStack stack2, ModelTransformationMode modelTransformationMode, boolean flag, MatrixStack matrices2, VertexConsumerProvider vertexConsumers2, int i2
   );

   @Inject(
      method = "renderFirstPersonItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
      )
   )
   private void onRenderItem(
      AbstractClientPlayerEntity player,
      float tickDelta,
      float pitch,
      Hand hand,
      float swingProgress,
      ItemStack item,
      float equipProgress,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      int light,
      CallbackInfo ci
   ) {
      GGBoyClient.EVENT_BUS.post(RenderFirstPersonItemEvent.create(hand, matrices));
   }

   @Inject(
      method = "renderFirstPersonItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderArmHoldingItem(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IFFLnet/minecraft/util/Arm;)V"
      )
   )
   private void onRenderArm(
      AbstractClientPlayerEntity player,
      float tickDelta,
      float pitch,
      Hand hand,
      float swingProgress,
      ItemStack item,
      float equipProgress,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      int light,
      CallbackInfo ci
   ) {
      GGBoyClient.EVENT_BUS.post(RenderHeldArmEvent.create(hand, matrices));
   }

   @WrapOperation(
      method = "renderFirstPersonItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V",
         ordinal = 1
      )
   )
   private void onSpearUseRender(
      HeldItemRenderer instance,
      MatrixStack matrices,
      Arm arm,
      float equipProgress,
      Operation<Void> original,
      @Local(argsOnly = true) AbstractClientPlayerEntity player,
      @Local(argsOnly = true, ordinal = 0) float tickProgress,
      @Local(argsOnly = true) ItemStack itemStack
   ) {
      if (((SpearAura)GGBoyClient.moduleManager.getModule(SpearAura.class)).spearModel.getValue()
         && ((SpearAura)GGBoyClient.moduleManager.getModule(SpearAura.class)).isSpearItem(itemStack)) {
         boolean bl2 = arm == Arm.RIGHT;
         int l = bl2 ? 1 : -1;
         matrices.translate(l * 0.56F, -0.52F, -0.72F);
         float f = itemStack.getMaxUseTime(player) - (player.getItemUseTimeLeft() - tickProgress + 1.0F);
         KineticAnimations.applyFirstPerson(
            itemStack.getItem(), ((SpearAura)GGBoyClient.moduleManager.getModule(SpearAura.class)).getAttackCooldown(player, tickProgress), matrices, f, arm, itemStack
         );
      } else {
         original.call(instance, matrices, arm, equipProgress);
      }
   }

   @Unique
   private boolean isEating(PlayerEntity player, ItemStack item, Hand hand) {
      return player.isUsingItem()
         && player.getItemUseTimeLeft() > 0
         && player.getActiveHand() == hand
         && (item.getUseAction().equals(UseAction.EAT) || item.getUseAction().equals(UseAction.DRINK));
   }

   @Unique
   private static float getV(MatrixStack matrices, float v, float u) {
      float v1 = v;
      if (1.0F < v) {
         v1 = 1.0F;
      }

      if (0.1F < v1) {
         float w = MathHelper.sin((u - 0.1F) * 1.3F);
         float x = v1 - 0.1F;
         float y = w * x;
         matrices.translate(y * 0.0F, y * 0.004F, y * 0.0F);
      }

      return v1;
   }

   @Unique
   private static float getU(float tickDelta, @NotNull ItemStack item, @NotNull MatrixStack matrices, float o, @NotNull MinecraftClient client) {
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(o * 35.3F));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(o * -9.785F));

      assert null != client.player;

      LivingEntity playerEntity = client.player;
      return item.getMaxUseTime(playerEntity) - (playerEntity.getItemUseTimeLeft() - tickDelta + 1.0F);
   }

   @WrapOperation(
      method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F", ordinal = 2)
   )
   private float renderItem$lerpMainhand(float delta, float start, float end, Operation<Float> original) {
      if (((HandProgress)GGBoyClient.moduleManager.getModule(HandProgress.class)).isEnabled()
         && ((HandProgress)GGBoyClient.moduleManager.getModule(HandProgress.class)).modifyMainhand.getValue()) {
         float progress = ((HandProgress)GGBoyClient.moduleManager.getModule(HandProgress.class)).mainhandProgress.getValue().floatValue();
         return MathHelper.lerp(delta, progress, progress);
      } else {
         return MathHelper.lerp(delta, start, end);
      }
   }

   @WrapOperation(
      method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F", ordinal = 3)
   )
   private float renderItem$lerpOffhand(float delta, float start, float end, Operation<Float> original) {
      if (((HandProgress)GGBoyClient.moduleManager.getModule(HandProgress.class)).isEnabled()
         && ((HandProgress)GGBoyClient.moduleManager.getModule(HandProgress.class)).modifyOffhand.getValue()) {
         float progress = ((HandProgress)GGBoyClient.moduleManager.getModule(HandProgress.class)).offhandProgress.getValue().floatValue();
         return MathHelper.lerp(delta, progress, progress);
      } else {
         return MathHelper.lerp(delta, start, end);
      }
   }

   @WrapOperation(
      method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
      )
   )
   private void renderItem$renderFirstPersonItem(
      HeldItemRenderer instance,
      AbstractClientPlayerEntity player,
      float tickDelta,
      float pitch,
      Hand hand,
      float swingProgress,
      ItemStack item,
      float equipProgress,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      int light,
      Operation<Void> original
   ) {
      HeldItemVertexConsumerEvent event = new HeldItemVertexConsumerEvent(vertexConsumers);
      GGBoyClient.EVENT_BUS.post(event);
      original.call(instance, player, tickDelta, pitch, hand, swingProgress, item, equipProgress, matrices, event.getVertexConsumers(), light);
   }

   @Inject(
      method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
      at = @At("TAIL")
   )
   private void renderItem$TAIL(float tickDelta, MatrixStack matrices, Immediate vertexConsumers, ClientPlayerEntity player, int light, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new RenderHeldItemEndEvent());
   }

   @Inject(method = "applyEatOrDrinkTransformation", at = @At("HEAD"), cancellable = true)
   private void applyEatOrDrinkTransformation(MatrixStack matrices, float tickDelta, Arm arm, ItemStack stack, PlayerEntity player, CallbackInfo ci) {
      if (((HandProgress)GGBoyClient.moduleManager.getModule(HandProgress.class)).isEnabled()
         && ((HandProgress)GGBoyClient.moduleManager.getModule(HandProgress.class)).staticEating.getValue()) {
         this.applyEatOrDrinkTransformation(matrices, tickDelta, arm, stack, player);
         ci.cancel();
      }
   }

   @Unique
   private void applyEatOrDrinkTransformation(MatrixStack matrices, float tickDelta, Arm arm, ItemStack stack, PlayerEntity player) {
      HandProgress module = (HandProgress)GGBoyClient.moduleManager.getModule(HandProgress.class);
      float f = player.getItemUseTimeLeft() - tickDelta + 1.0F;
      float g = f / stack.getMaxUseTime(player);
      float h;
      if (module.isEnabled() && module.staticEating.getValue()) {
         h = 1.0F;
      } else {
         if (g < 0.8F) {
            h = MathHelper.abs(MathHelper.cos(f / 4.0F * (float) Math.PI) * 0.1F);
            matrices.translate(0.0F, h, 0.0F);
         }

         h = 1.0F - (float)Math.pow(g, 27.0);
      }

      int i = arm == Arm.RIGHT ? 1 : -1;
      matrices.translate(h * 0.6F * i, h * -0.5F, h * 0.0F);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * h * 90.0F));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(h * 10.0F));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * h * 30.0F));
   }
}
