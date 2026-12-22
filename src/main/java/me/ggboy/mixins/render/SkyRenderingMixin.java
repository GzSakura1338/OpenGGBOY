package me.ggboy.mixins.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.visuals.Atmosphere;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix3f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SkyRendering.class)
public class SkyRenderingMixin implements MinecraftAccess {
   @Unique
   private VertexBuffer starBuffer;

   @Inject(method = "renderStars", at = @At("HEAD"), cancellable = true)
   private void renderStars_(Fog fog, float color, MatrixStack matrices, CallbackInfo ci) {
      if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).isEnabled()
         && ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).modifyStar.getValue()
         && mc.isWindowFocused()) {
         label15: {
            if (this.starBuffer != null) {
               Atmosphere atmosphere = (Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class);
               if (!Atmosphere.skyOverrideActive) {
                  break label15;
               }
            }

            Atmosphere atmosphere2 = (Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class);
            Atmosphere.skyOverrideActive = false;
            this.starBuffer = VertexBuffer.createAndUpload(DrawMode.QUADS, VertexFormats.POSITION, vertexConsumer -> {
               Random random = Random.create(10842L);
               java.util.Random random_ = new java.util.Random();
               int nums = (int)(1500.0F * ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).starMultiple.getValue().floatValue());

               for (int j = 0; j < nums; j++) {
                  float g = random.nextFloat() * 2.0F - 1.0F;
                  float h = random.nextFloat() * 2.0F - 1.0F;
                  float k = random.nextFloat() * 2.0F - 1.0F;
                  float defaultSize = 0.15F * ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).starSize.getValue().floatValue();
                  float shine = 1.0F;
                  if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).shine.getValue()) {
                     shine = random_.nextFloat();
                  }

                  float l = defaultSize * shine + random.nextFloat() * 0.1F;
                  float m = MathHelper.magnitude(g, h, k);
                  if (!(m <= 0.010000001F) && !(m >= 1.0F)) {
                     Vector3f vector3f = new Vector3f(g, h, k).normalize(100.0F);
                     float n = (float)(random.nextDouble() * (float) Math.PI * 2.0);
                     Matrix3f matrix3f = new Matrix3f().rotateTowards(new Vector3f(vector3f).negate(), new Vector3f(0.0F, 1.0F, 0.0F)).rotateZ(-n);
                     vertexConsumer.vertex(new Vector3f(l, -l, 0.0F).mul(matrix3f).add(vector3f));
                     vertexConsumer.vertex(new Vector3f(l, l, 0.0F).mul(matrix3f).add(vector3f));
                     vertexConsumer.vertex(new Vector3f(-l, l, 0.0F).mul(matrix3f).add(vector3f));
                     vertexConsumer.vertex(new Vector3f(-l, -l, 0.0F).mul(matrix3f).add(vector3f));
                  }
               }
            });
         }

         Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
         matrix4fStack.pushMatrix();
         matrix4fStack.mul(matrices.peek().getPositionMatrix());
         RenderSystem.setShaderColor(Color.WHITE.getRed(), Color.WHITE.getGreen(), Color.WHITE.getBlue(), Color.WHITE.getAlpha());
         RenderSystem.setShaderFog(Fog.DUMMY);
         this.starBuffer.draw(RenderLayer.getStars());
         RenderSystem.setShaderFog(fog);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         matrix4fStack.popMatrix();
         ci.cancel();
      }
   }
}
