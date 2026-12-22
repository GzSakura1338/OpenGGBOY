package me.ggboy.mixins.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.impl.RenderEntityEvent;
import me.ggboy.events.impl.WorldRenderEvent;
import me.ggboy.modules.visuals.BlockHighlight;
import me.ggboy.modules.visuals.Chams;
import me.ggboy.modules.visuals.Freecam;
import me.ggboy.modules.visuals.NoInterpolation;
import me.ggboy.modules.visuals.NoRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin implements MinecraftAccess {
   @Shadow
   @Final
   private EntityRenderDispatcher entityRenderDispatcher;
   @Unique
   boolean renderingEntity = false;
   @Unique
   boolean renderingChams = false;

   @Inject(method = "render", at = @At("HEAD"))
   private void render(
      ObjectAllocator allocator,
      RenderTickCounter tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      Matrix4f positionMatrix,
      Matrix4f projectionMatrix,
      CallbackInfo info,
      @Local(argsOnly = true) LocalBooleanRef blockOutline
   ) {
      if (GGBoyClient.moduleManager != null && ((BlockHighlight)GGBoyClient.moduleManager.getModule(BlockHighlight.class)).isEnabled()) {
         blockOutline.set(false);
      }
   }

   @ModifyArg(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/WorldRenderer;setupTerrain(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;ZZ)V"
      ),
      index = 3
   )
   private boolean render$setupTerrain(boolean spectator) {
      return ((Freecam)GGBoyClient.moduleManager.getModule(Freecam.class)).isEnabled() || spectator;
   }

   @Inject(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V", ordinal = 0, shift = Shift.BEFORE)
   )
   private void render$swap(
      ObjectAllocator allocator,
      RenderTickCounter tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      Matrix4f positionMatrix,
      Matrix4f projectionMatrix,
      CallbackInfo info
   ) {
      GGBoyClient.EVENT_BUS.post(new WorldRenderEvent());
   }

   @Inject(method = "hasBlindnessOrDarkness(Lnet/minecraft/client/render/Camera;)Z", at = @At("HEAD"), cancellable = true)
   private void hasBlindnessOrDarkness(Camera camera, CallbackInfoReturnable<Boolean> info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).blindness.getValue()) {
         info.setReturnValue(false);
      }
   }

   @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
   private void renderEntity$HEAD(
      Entity entity,
      double cameraX,
      double cameraY,
      double cameraZ,
      float tickDelta,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      CallbackInfo info
   ) {
      if (entity != MinecraftClient.getInstance().player
         && entity instanceof PlayerEntity
         && ((NoInterpolation)GGBoyClient.moduleManager.getModule(NoInterpolation.class)).isEnabled()) {
         RenderEntityEvent event = new RenderEntityEvent(entity, vertexConsumers);
         GGBoyClient.EVENT_BUS.post(event);
         this.entityRenderDispatcher
            .render(
               entity,
               entity.getX() - cameraX,
               entity.getY() - cameraY,
               entity.getZ() - cameraZ,
               tickDelta,
               matrices,
               event.getVertexConsumers(),
               this.entityRenderDispatcher.getLight(entity, tickDelta)
            );
         info.cancel();
      }
   }

   @WrapOperation(
      method = "renderEntity",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/EntityRenderDispatcher;render(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
      )
   )
   private <E extends Entity> void renderEntity$render(
      EntityRenderDispatcher instance,
      E entity,
      double x,
      double y,
      double z,
      float tickDelta,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      int light,
      Operation<Void> original
   ) {
      RenderEntityEvent event = new RenderEntityEvent(entity, vertexConsumers);
      GGBoyClient.EVENT_BUS.post(event);
      original.call(instance, entity, x, y, z, tickDelta, matrices, event.getVertexConsumers(), light);
   }

   @Inject(method = "onResized", at = @At("TAIL"))
   private void onResized(int width, int height, CallbackInfo info) {
      if (GGBoyClient.outlineRenderer != null) {
         GGBoyClient.outlineRenderer.resize(width, height);
      }
   }

   @Inject(method = "renderEntity", at = @At("HEAD"))
   private void injectChamsForEntity(
      Entity entity,
      double cameraX,
      double cameraY,
      double cameraZ,
      float tickDelta,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      CallbackInfo ci
   ) {
      Chams chamsModule = (Chams)GGBoyClient.moduleManager.getModule(Chams.class);
      if (chamsModule.isEnabled() && chamsModule.perspective2.getValue()) {
         if (chamsModule.shouldRenderEntity(entity)) {
            if (this.renderingEntity) {
               mc.getBufferBuilders().getEntityVertexConsumers().draw();
               this.renderingEntity = false;
            }

            GL11.glEnable(32823);
            GL11.glPolygonOffset(1.0F, -1000000.0F);
            this.renderingChams = true;
         } else {
            this.renderingEntity = true;
         }
      }
   }

   @Inject(method = "renderEntity", at = @At("RETURN"))
   private void injectChamsForEntityPost(
      Entity entity,
      double cameraX,
      double cameraY,
      double cameraZ,
      float tickDelta,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      CallbackInfo ci
   ) {
      Chams chamsModule = (Chams)GGBoyClient.moduleManager.getModule(Chams.class);
      if (chamsModule.isEnabled() && chamsModule.perspective2.getValue() && this.renderingChams) {
         mc.getBufferBuilders().getEntityVertexConsumers().draw();
         GL11.glPolygonOffset(1.0F, 1000000.0F);
         GL11.glDisable(32823);
         this.renderingChams = false;
      }
   }
}
