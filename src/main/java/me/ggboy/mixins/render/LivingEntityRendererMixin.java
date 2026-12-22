package me.ggboy.mixins.render;

import java.awt.Color;
import java.util.HashMap;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.PlayerEntityRendererAccess;
import me.ggboy.api.ducks.StaticPlayerAccess;
import me.ggboy.modules.visuals.EntityModifier;
import me.ggboy.modules.visuals.NoRender;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(value = LivingEntityRenderer.class, priority = 999)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
   extends EntityRenderer<T, S>
   implements PlayerEntityRendererAccess,
   MinecraftAccess {
   @Shadow
   protected M model;
   @Shadow
   public final ItemModelManager itemModelResolver;
   private HashMap<PlayerEntity, Float> playerSizeMap = new HashMap<>();
   private HashMap<PlayerEntity, Float> playerColorMap = new HashMap<>();

   @Shadow
   public abstract int getMixColor(S s);

   @Shadow
   public abstract float getAnimationCounter(S s);

   @Shadow
   @Nullable
   public abstract RenderLayer getRenderLayer(S s, boolean flag, boolean flag2, boolean flag3);

   @Shadow
   public abstract boolean isVisible(S s);

   @Shadow
   public abstract void setupTransforms(S s, MatrixStack flag, float flag2, float flag3);

   @Shadow
   public abstract void scale(S s, MatrixStack flag);

   @Shadow
   private static float clampBodyYaw(LivingEntity entity, float degrees, float tickDelta) {
      return 0.0F;
   }

   @Shadow
   public static boolean shouldFlipUpsideDown(LivingEntity entity) {
      return false;
   }

   public LivingEntityRendererMixin(Context context, ItemModelManager itemModelResolver) {
      super(context);
      this.itemModelResolver = itemModelResolver;
   }

   @Inject(
      method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void render(S livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).corpses.getValue()
         && livingEntityRenderState.deathTime > 0.0F) {
         info.cancel();
      }
   }

   @ModifyArgs(
      method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V", ordinal = 1)
   )
   private void render$scale(Args args, S livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
      if (((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).isEnabled()
         && ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).players2.getValue()) {
         if (!(((Object) this) instanceof PlayerEntityRenderer)) {
            return;
         }

         if (!((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).dynamicScale.getValue()) {
            args.set(0, -((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).playerScale.getValue().floatValue());
            args.set(1, -((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).playerScale.getValue().floatValue());
            args.set(2, ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).playerScale.getValue().floatValue());
         } else {
            PlayerEntityRenderState playerEntityRenderState = (PlayerEntityRenderState)livingEntityRenderState;
            String name = playerEntityRenderState.name;
            if (mc.player.getName().getString().equals(name)) {
               return;
            }

            HashMap<PlayerEntity, Float> playerMap_ = new HashMap<>();

            for (PlayerEntity playerEntity : mc.world.getPlayers()) {
               if (playerEntity.getName().getString().equals(name)
                  && !playerEntity.isDead()
                  && PlayerUtils.distanceTo(playerEntity)
                     < ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).dynamicRange.getValue().floatValue()
                  && !GGBoyClient.friendManager.isFriend(playerEntity.getName().getString())) {
                  float scale = 1.0F;
                  if (this.playerSizeMap.containsKey(playerEntity)) {
                     scale = (Float)this.playerSizeMap.get(playerEntity) - 0.01F;
                  }

                  if (scale < playerEntity.getHealth() / 20.0F) {
                     scale = 1.0F;
                  }

                  if (scale <= ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).minScale.getValue().floatValue()) {
                     scale = 1.0F;
                  }

                  args.set(0, -scale);
                  args.set(1, -scale);
                  args.set(2, scale);
                  playerMap_.put(playerEntity, scale);
               }
            }

            this.playerSizeMap = playerMap_;
         }
      }
   }

   @ModifyArgs(
      method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"
      )
   )
   private void render$render(Args args, S livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
      if (((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).isEnabled()
         && ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).players2.getValue()) {
         if (!(((Object) this) instanceof PlayerEntityRenderer)) {
            return;
         }

         if (!((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).dynamicColor.getValue()) {
            args.set(4, ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).playerColor.getColor().getRGB());
         } else {
            PlayerEntityRenderState playerEntityRenderState = (PlayerEntityRenderState)livingEntityRenderState;
            String name = playerEntityRenderState.name;
            if (mc.player.getName().getString().equals(name)) {
               return;
            }

            HashMap<PlayerEntity, Float> playerMap_ = new HashMap<>();

            for (PlayerEntity playerEntity : mc.world.getPlayers()) {
               if (playerEntity.getName().getString().equals(name)
                  && !playerEntity.isDead()
                  && PlayerUtils.distanceTo(playerEntity)
                     < ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).dynamicRange.getValue().floatValue()
                  && !GGBoyClient.friendManager.isFriend(playerEntity.getName().getString())) {
                  float scale = 1.0F;
                  if (this.playerColorMap.containsKey(playerEntity)) {
                     scale = (Float)this.playerColorMap.get(playerEntity) - 0.01F;
                  }

                  if (scale < playerEntity.getHealth() / 20.0F) {
                     scale = 1.0F;
                  }

                  Color color = new Color(
                     ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).playerColor.getColor().getRed(),
                     ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).playerColor.getColor().getGreen(),
                     ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).playerColor.getColor().getBlue(),
                     (int)(255.0F * scale)
                  );
                  args.set(4, color.getRGB());
                  playerMap_.put(playerEntity, scale);
               }
            }

            this.playerColorMap = playerMap_;
         }
      }
   }

   @Overwrite
   public void updateRenderState(T livingEntity, S livingEntityRenderState, float f) {
      if (((StaticPlayerAccess)livingEntity).sydney$isStaticPlayerEntity()) {
         f = 1.0F;
      }

      super.updateRenderState(livingEntity, livingEntityRenderState, f);
      float g = MathHelper.lerpAngleDegrees(f, livingEntity.prevHeadYaw, livingEntity.headYaw);
      if (livingEntity == mc.player && GGBoyClient.rotationManager.isRotationActive()) {
         livingEntityRenderState.bodyYaw = GGBoyClient.rotationManager.getSmoothedRenderRotation()[0];
         livingEntityRenderState.yawDegrees = MathHelper.wrapDegrees(GGBoyClient.rotationManager.getSmoothedRenderRotation()[0] - livingEntityRenderState.bodyYaw);
         livingEntityRenderState.pitch = GGBoyClient.rotationManager.getSmoothedRenderRotation()[1];
      } else {
         livingEntityRenderState.bodyYaw = clampBodyYaw(livingEntity, g, f);
         livingEntityRenderState.yawDegrees = MathHelper.wrapDegrees(g - livingEntityRenderState.bodyYaw);
         livingEntityRenderState.pitch = livingEntity.getLerpedPitch(f);
      }

      livingEntityRenderState.customName = livingEntity.getCustomName();
      livingEntityRenderState.flipUpsideDown = shouldFlipUpsideDown(livingEntity);
      if (livingEntityRenderState.flipUpsideDown) {
         livingEntityRenderState.pitch *= -1.0F;
         livingEntityRenderState.yawDegrees *= -1.0F;
      }

      if (!livingEntity.hasVehicle() && livingEntity.isAlive()) {
         livingEntityRenderState.limbFrequency = livingEntity.limbAnimator.getPos(f);
         livingEntityRenderState.limbAmplitudeMultiplier = livingEntity.limbAnimator.getSpeed(f);
      } else {
         livingEntityRenderState.limbFrequency = 0.0F;
         livingEntityRenderState.limbAmplitudeMultiplier = 0.0F;
      }

      if (livingEntity.getVehicle() instanceof LivingEntity livingEntity2) {
         livingEntityRenderState.headItemAnimationProgress = livingEntity2.limbAnimator.getPos(f);
      } else {
         livingEntityRenderState.headItemAnimationProgress = livingEntityRenderState.limbFrequency;
      }

      livingEntityRenderState.baseScale = livingEntity.getScale();
      livingEntityRenderState.ageScale = livingEntity.getScaleFactor();
      livingEntityRenderState.pose = livingEntity.getPose();
      livingEntityRenderState.sleepingDirection = livingEntity.getSleepingDirection();
      if (livingEntityRenderState.sleepingDirection != null) {
         livingEntityRenderState.standingEyeHeight = livingEntity.getEyeHeight(EntityPose.STANDING);
      }

      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).armor.getValue()) {
         livingEntityRenderState.wearingSkullType = null;
         livingEntityRenderState.wearingSkullProfile = null;
         livingEntityRenderState.headItemRenderState.clear();
      } else {
         livingEntityRenderState.shaking = livingEntity.isFrozen();
         livingEntityRenderState.baby = livingEntity.isBaby();
         livingEntityRenderState.touchingWater = livingEntity.isTouchingWater();
         livingEntityRenderState.usingRiptide = livingEntity.isUsingRiptide();
         livingEntityRenderState.hurt = livingEntity.hurtTime > 0 || livingEntity.deathTime > 0;
         ItemStack itemStack = livingEntity.getEquippedStack(EquipmentSlot.HEAD);
         if (itemStack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractSkullBlock abstractSkullBlock) {
            livingEntityRenderState.wearingSkullType = abstractSkullBlock.getSkullType();
            livingEntityRenderState.wearingSkullProfile = itemStack.get(DataComponentTypes.PROFILE);
            livingEntityRenderState.headItemRenderState.clear();
         } else {
            livingEntityRenderState.wearingSkullType = null;
            livingEntityRenderState.wearingSkullProfile = null;
            if (!ArmorFeatureRenderer.hasModel(itemStack, EquipmentSlot.HEAD)) {
               this.itemModelResolver
                  .updateForLivingEntity(livingEntityRenderState.headItemRenderState, itemStack, ModelTransformationMode.HEAD, false, livingEntity);
            } else {
               livingEntityRenderState.headItemRenderState.clear();
            }
         }
      }

      livingEntityRenderState.shaking = livingEntity.isFrozen();
      livingEntityRenderState.baby = livingEntity.isBaby();
      livingEntityRenderState.touchingWater = livingEntity.isTouchingWater();
      livingEntityRenderState.usingRiptide = livingEntity.isUsingRiptide();
      livingEntityRenderState.hurt = livingEntity.hurtTime > 0 || livingEntity.deathTime > 0;
      livingEntityRenderState.deathTime = livingEntity.deathTime > 0 ? livingEntity.deathTime + f : 0.0F;
      livingEntityRenderState.invisibleToPlayer = livingEntityRenderState.invisible && livingEntity.isInvisibleTo(mc.player);
      livingEntityRenderState.hasOutline = mc.hasOutline(livingEntity);
   }

   @Override
   public void sydney$render(LivingEntityRenderState livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
      if (!((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         || !((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).corpses.getValue()
         || !(livingEntityRenderState.deathTime > 0.0F)) {
         matrixStack.push();
         if (livingEntityRenderState.isInPose(EntityPose.SLEEPING)) {
            Direction direction = livingEntityRenderState.sleepingDirection;
            if (direction != null) {
               float f = livingEntityRenderState.standingEyeHeight - 0.1F;
               matrixStack.translate(-direction.getOffsetX() * f, 0.0F, -direction.getOffsetZ() * f);
            }
         }

         float g = livingEntityRenderState.baseScale;
         matrixStack.scale(g, g, g);
         this.setupTransforms((S)livingEntityRenderState, matrixStack, livingEntityRenderState.bodyYaw, g);
         matrixStack.scale(-1.0F, -1.0F, 1.0F);
         this.scale((S)livingEntityRenderState, matrixStack);
         matrixStack.translate(0.0F, -1.501F, 0.0F);
         this.model.setAngles((S)livingEntityRenderState);
         boolean bl = this.isVisible((S)livingEntityRenderState);
         boolean bl2 = !bl && !livingEntityRenderState.invisibleToPlayer;
         RenderLayer renderLayer = this.getRenderLayer((S)livingEntityRenderState, bl, bl2, livingEntityRenderState.hasOutline);
         if (renderLayer != null) {
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(renderLayer);
            int j = LivingEntityRenderer.getOverlay(livingEntityRenderState, this.getAnimationCounter((S)livingEntityRenderState));
            int k = bl2 ? 654311423 : -1;
            int l = ColorHelper.mix(k, this.getMixColor((S)livingEntityRenderState));
            this.model.render(matrixStack, vertexConsumer, i, j, l);
         }

         matrixStack.pop();
      }
   }
}
