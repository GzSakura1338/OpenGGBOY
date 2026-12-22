package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.visuals.NoRender;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin implements MinecraftAccess {
   @Inject(
      method = "render(Lnet/minecraft/client/render/block/entity/BlockEntityRenderer;Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private static <T extends BlockEntity> void render(
      BlockEntityRenderer<T> renderer, T blockEntity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo info
   ) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && !((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).tileEntities.getValue().equals("None")
         && (
            ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).tileEntities.getValue().equals("Always")
               || ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).tileEntities.getValue().equals("Distance")
                  && Math.sqrt(mc.player.squaredDistanceTo(blockEntity.getPos().getX(), blockEntity.getPos().getY(), blockEntity.getPos().getZ()))
                     > ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).tileDistance.getValue().floatValue()
         )) {
         info.cancel();
      }
   }

   @Inject(
      method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private <E extends BlockEntity> void render(E blockEntity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && !((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).tileEntities.getValue().equals("None")
         && (
            ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).tileEntities.getValue().equals("Always")
               || ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).tileEntities.getValue().equals("Distance")
                  && Math.sqrt(mc.player.squaredDistanceTo(blockEntity.getPos().getX(), blockEntity.getPos().getY(), blockEntity.getPos().getZ()))
                     > ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).tileDistance.getValue().floatValue()
         )) {
         info.cancel();
      }
   }
}
