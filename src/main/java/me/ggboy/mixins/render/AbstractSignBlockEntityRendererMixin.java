package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.NoRender;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.AbstractSignBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(AbstractSignBlockEntityRenderer.class)
public class AbstractSignBlockEntityRendererMixin {
   @Inject(method = "renderText", at = @At("HEAD"), cancellable = true)
   private void renderText(
      BlockPos pos,
      SignText signText,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      int light,
      int lineHeight,
      int lineWidth,
      boolean front,
      CallbackInfo info
   ) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).signText.getValue()) {
         info.cancel();
      }
   }
}
