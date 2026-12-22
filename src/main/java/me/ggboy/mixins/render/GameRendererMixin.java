package me.ggboy.mixins.render;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.Render3DEndEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.events.impl.Render3DLateEvent;
import me.ggboy.events.impl.RenderWorldEndEvent;
import me.ggboy.modules.misc.FOVModifier;
import me.ggboy.modules.player.NoEntityTrace;
import me.ggboy.modules.visuals.AspectRatio;
import me.ggboy.modules.visuals.Freecam;
import me.ggboy.modules.visuals.NoRender;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.RenderUtils;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.profiler.Profilers;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   private float zoom;
   @Shadow
   private float zoomX;
   @Shadow
   private float zoomY;
   @Shadow
   private float viewDistance;

   @Inject(method = "renderWorld", at = @At("HEAD"))
   private void renderWorld$HEAD(RenderTickCounter tickCounter, CallbackInfo info) {
      RenderUtils.resetQueues();
   }

   @Inject(
      method = "renderWorld",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
         shift = Shift.AFTER
      )
   )
   private void renderWorld$swap(
      RenderTickCounter tickCounter,
      CallbackInfo info,
      @Local(ordinal = 2) Matrix4f matrix4f3,
      @Local(ordinal = 1) float tickDelta,
      @Local MatrixStack matrixStack
   ) {
      RenderSystem.getModelViewStack().pushMatrix();
      RenderSystem.getModelViewStack().mul(matrix4f3);
      RenderSystem.getModelViewStack().mul(matrixStack.peek().getPositionMatrix().invert());
      GGBoyClient.EVENT_BUS.post(new Render3DEvent(matrixStack, tickDelta));
      RenderUtils.flushBatches(RenderUtils.list, RenderUtils.lineSegments, false);
      RenderUtils.flushBatches(RenderUtils.depthFillQuads, RenderUtils.depthLineSegments, true);
      GGBoyClient.EVENT_BUS.post(new Render3DLateEvent(matrixStack, tickDelta));
      GGBoyClient.EVENT_BUS.post(new Render3DEndEvent());
      RenderSystem.getModelViewStack().popMatrix();
   }

   @Inject(method = "renderWorld", at = @At("TAIL"))
   private void renderWorld$TAIL(RenderTickCounter renderTickCounter, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new RenderWorldEndEvent());
   }

   @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
   private void tiltViewWhenHurt(CallbackInfo info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).hurtCamera.getValue()) {
         info.cancel();
      }
   }

   @Inject(
      method = "updateCrosshairTarget",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/GameRenderer;findCrosshairTarget(Lnet/minecraft/entity/Entity;DDF)Lnet/minecraft/util/hit/HitResult;"
      ),
      cancellable = true
   )
   private void updateCrosshairTarget(float tickDelta, CallbackInfo info) {
      if (((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).isEnabled()) {
         Profilers.get().pop();
         this.client.crosshairTarget = WorldUtils.raycastFromAngles(
            ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedYaw(),
            ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedPitch(),
            ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedX(),
            ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedY(),
            ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).getInterpolatedZ()
         );
         info.cancel();
      }
   }

   @ModifyExpressionValue(
      method = "findCrosshairTarget",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"
      )
   )
   @Nullable
   private EntityHitResult findCrosshairTarget(@Nullable EntityHitResult original) {
      return ((NoEntityTrace)GGBoyClient.moduleManager.getModule(NoEntityTrace.class)).isEnabled()
            && ((NoEntityTrace)GGBoyClient.moduleManager.getModule(NoEntityTrace.class)).shouldIgnoreEntities()
         ? null
         : original;
   }

   @Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true)
   private void showFloatingItem(ItemStack floatingItem, CallbackInfo info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).totemAnimation.getValue()) {
         info.cancel();
      }
   }

   @Inject(
      method = "renderWorld",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
         shift = Shift.AFTER
      )
   )
   private void renderWorld(RenderTickCounter tickCounter, CallbackInfo info, @Local(ordinal = 0) Matrix4f matrix4f) {
      MatrixStack matrix = new MatrixStack();
      matrix.peek().getPositionMatrix().mul(matrix4f);
      Render2DUtils.matrix.set(RenderSystem.getProjectionMatrix());
      Render2DUtils.modelViewMatrix.set(RenderSystem.getModelViewMatrix());
      Render2DUtils.positionMatrix.set(matrix.peek().getPositionMatrix());
   }

   @Inject(method = "getFov", at = @At("TAIL"), cancellable = true)
   private void getFOV(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> info) {
      FOVModifier module = (FOVModifier)GGBoyClient.moduleManager.getModule(FOVModifier.class);
      if (module.isEnabled()) {
         if ((Float)info.getReturnValue() == 70.0F && !module.items.getValue()) {
            return;
         }

         info.setReturnValue(module.fOV.getValue().floatValue());
      }
   }

   @Inject(method = "getBasicProjectionMatrix", at = @At("TAIL"), cancellable = true)
   public void getBasicProjectionMatrix(float fovDegrees, CallbackInfoReturnable<Matrix4f> info) {
      if (((AspectRatio)GGBoyClient.moduleManager.getModule(AspectRatio.class)).isEnabled()) {
         MatrixStack matrixStack = new MatrixStack();
         matrixStack.peek().getPositionMatrix().identity();
         if (this.zoom != 1.0F) {
            matrixStack.translate(this.zoomX, -this.zoomY, 0.0F);
            matrixStack.scale(this.zoom, this.zoom, 1.0F);
         }

         matrixStack.peek()
            .getPositionMatrix()
            .mul(
               new Matrix4f()
                  .setPerspective(
                     (float)(fovDegrees * (float) (Math.PI / 180.0)),
                     ((AspectRatio)GGBoyClient.moduleManager.getModule(AspectRatio.class)).ratio.getValue().floatValue(),
                     0.05F,
                     this.viewDistance * 4.0F
                  )
            );
         info.setReturnValue(matrixStack.peek().getPositionMatrix());
      }
   }
}
