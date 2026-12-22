package me.ggboy.mixins.accessors;

import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(TextRenderer.class)
public interface TextRendererAccessor {
   @Invoker("drawLayer")
   float invokeDrawLayer(
      String s,
      float f,
      float f2,
      int i,
      boolean flag,
      Matrix4f matrix,
      VertexConsumerProvider vertexConsumers,
      TextLayerType textLayerType,
      int i2,
      int i3,
      boolean flag2
   );

   @Invoker("tweakTransparency")
   static int invokeTweakTransparency(int argb) {
      throw new AssertionError();
   }
}
