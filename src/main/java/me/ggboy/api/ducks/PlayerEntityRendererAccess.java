package me.ggboy.api.ducks;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
public interface PlayerEntityRendererAccess {
   void sydney$render(LivingEntityRenderState livingEntityRenderState, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int i);
}
