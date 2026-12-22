package me.ggboy.render;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.function.Function;
import lombok.Generated;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.mixins.accessors.GameRendererAccessor;
import me.ggboy.mixins.accessors.PostEffectProcessorAccessor;
import me.ggboy.mixins.accessors.RenderLayerMultiPhaseAccessor;
import me.ggboy.mixins.accessors.RenderLayerMultiPhaseParametersAccessor;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer.MultiPhase;
import net.minecraft.client.render.RenderLayer.MultiPhaseParameters;
import net.minecraft.client.render.RenderLayer.OutlineMode;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase.Target;
import net.minecraft.client.render.RenderPhase.TextureBase;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumers;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
public class OutlineRenderer implements MinecraftAccess {
   private final OutlineVertexConsumerProvider outlineConsumers = new OutlineVertexConsumerProvider(VertexConsumerProvider.immediate(new BufferAllocator(256)));
   private final Framebuffer framebuffer = new SimpleFramebuffer(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight(), true);
   private final Target shaderTarget;
   private final Function layerCache;

   public VertexConsumerProvider wrapVertexConsumers(VertexConsumerProvider vertexConsumers, Color color) {
      return arg -> {
         VertexConsumer vertexConsumer = vertexConsumers.getBuffer(arg);
         if (arg instanceof MultiPhase && ((RenderLayerMultiPhaseParametersAccessor)(Object)((RenderLayerMultiPhaseAccessor)arg).invokeGetPhases()).getOutlineMode() != OutlineMode.NONE) {
            this.outlineConsumers.setColor(color.getRed(), color.getGreen(), color.getBlue(), 255);
            VertexConsumer vertexConsumer2 = this.outlineConsumers.getBuffer((RenderLayer)this.layerCache.apply(((RenderLayerMultiPhaseParametersAccessor)(Object)((RenderLayerMultiPhaseAccessor)arg).invokeGetPhases()).getTexture()));
            return vertexConsumer2 != null ? VertexConsumers.union(vertexConsumer2, vertexConsumer) : vertexConsumer;
         } else {
            return vertexConsumer;
         }
      };
   }

   @Generated
   public Framebuffer getFramebuffer() {
      return this.framebuffer;
   }

   public void resize(int i, int i2) {
      if (this.framebuffer != null) {
         this.framebuffer.resize(i, i2);
      }
   }

   @Generated
   public Target getShaderTarget() {
      return this.shaderTarget;
   }

   public void applyPostEffect(int i, float f, float f2, float f3, float f4) {
      PostEffectProcessor postEffectProcessor = mc.getShaderLoader().loadPostEffect(Identifier.of("ggboy", "outline"), DefaultFramebufferSet.MAIN_ONLY);
      ShaderProgram program = ((PostEffectPass)((PostEffectProcessorAccessor)postEffectProcessor).getPasses().getFirst()).getProgram();
      program.addSamplerTexture("DiffuseSampler", this.framebuffer.getColorAttachment());
      program.getUniform("RenderMode").set(i);
      program.getUniform("FillOpacity").set(f);
      program.getUniform("GLOW_RANGE").set(f2);
      program.getUniform("GLOW_GRADIENT_STRENGTH").set(f3);
      program.getUniform("STEP").set(f4);
      postEffectProcessor.render(this.framebuffer, ((GameRendererAccessor)mc.gameRenderer).getPool());
      mc.getFramebuffer().beginWrite(false);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ZERO, DstFactor.ONE);
      this.framebuffer.drawInternal(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
      RenderSystem.disableBlend();
   }

   public void clearFramebuffer() {
      this.framebuffer.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.framebuffer.clear();
      mc.getFramebuffer().beginWrite(false);
   }

   @Generated
   public Function getLayerCache() {
      return this.layerCache;
   }

   private Function createLayerCache(Object obj) {
      return new TextureLayerCache(this, (Function)obj);
   }

   @Generated
   public OutlineVertexConsumerProvider getOutlineConsumers() {
      return this.outlineConsumers;
   }

   public OutlineRenderer() {
      this.framebuffer.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.shaderTarget = new Target("shader_target", () -> this.framebuffer.beginWrite(false), () -> mc.getFramebuffer().beginWrite(false));
      this.layerCache = this.createLayerCache(
         (Function)arg -> RenderLayer.of(
            "sydney_overlay",
            VertexFormats.POSITION_TEXTURE_COLOR,
            DrawMode.QUADS,
            1536,
            MultiPhaseParameters.builder()
               .program(RenderPhase.OUTLINE_PROGRAM)
               .texture(((TextureBase) arg))
               .depthTest(RenderPhase.ALWAYS_DEPTH_TEST)
               .target(this.shaderTarget)
               .build(OutlineMode.IS_OUTLINE)
         )
      );
   }
}
