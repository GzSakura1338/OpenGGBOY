package me.ggboy.render;

import me.ggboy.api.ducks.MultiPhaseAccess;
import me.ggboy.api.ducks.MultiPhaseParametersAccess;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
public class ModelOutlineVertexProvider implements VertexConsumerProvider {
   public static final ModelOutlineVertexProvider modelOutlineVertexProvider = new ModelOutlineVertexProvider();

   private ModelOutlineVertexProvider() {
   }

   @Override
   public VertexConsumer getBuffer(RenderLayer renderLayer) {
      return (VertexConsumer)(renderLayer instanceof MultiPhaseAccess arg && ((MultiPhaseParametersAccess)(Object)arg.sydney$getParameters()).sydney$getTarget() == RenderLayer.ITEM_ENTITY_TARGET
         ? NoopVertexConsumer.noopVertexConsumer
         : QuadLineVertexConsumer.quadLineVertexConsumer);
   }
}
