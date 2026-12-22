package me.ggboy.mixins.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.visuals.Shaders;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin implements MinecraftAccess {
   @WrapOperation(
      method = "render(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/EntityRenderer;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/EntityRenderDispatcher;renderFire(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/render/entity/state/EntityRenderState;Lorg/joml/Quaternionf;)V"
      )
   )
   private void render$renderFire(
      EntityRenderDispatcher instance,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      EntityRenderState renderState,
      Quaternionf rotation,
      Operation<Void> original
   ) {
      original.call(instance,
            matrices,
            ((Shaders)GGBoyClient.moduleManager.getModule(Shaders.class)).isEnabled() ? mc.getBufferBuilders().getEntityVertexConsumers() : vertexConsumers,
            renderState,
            rotation);
   }
}
