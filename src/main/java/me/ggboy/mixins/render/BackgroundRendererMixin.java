package me.ggboy.mixins.render;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.visuals.Atmosphere;
import me.ggboy.modules.visuals.NoRender;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BackgroundRenderer.FogType;
import net.minecraft.client.render.BackgroundRenderer.StatusEffectFogModifier;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.source.BiomeAccess;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
   @Shadow
   private static int waterFogColor = -1;
   @Shadow
   private static int nextWaterFogColor = -1;
   @Shadow
   private static long lastWaterFogColorUpdateTime = -1L;

   @ModifyArgs(
      method = "applyFog",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Fog;<init>(FFLnet/minecraft/client/render/FogShape;FFFF)V")
   )
   private static void applyFog(Args args, Camera camera, FogType fogType, Vector4f originalColor, float viewDistance, boolean thickenFog, float tickDelta) {
      if (fogType == FogType.FOG_TERRAIN
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).fog.getValue()) {
         args.set(0, viewDistance * 4.0F);
         args.set(1, viewDistance * 4.25F);
      } else if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).isEnabled()
         && ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).modifyFog.getValue()) {
         Color color = ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).computeFogColor();
         args.set(0, ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).fogStart.getValue().floatValue());
         args.set(1, ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).fogEnd.getValue().floatValue());
         if (!MinecraftAccess.mc.world.getDimension().bedWorks()) {
            args.set(3, color.getRed() / 255.0F);
            args.set(4, color.getGreen() / 255.0F);
            args.set(5, color.getBlue() / 255.0F);
            args.set(6, color.getAlpha() / 255.0F);
         }
      }
   }

   @Inject(
      method = "getFogModifier(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/client/render/BackgroundRenderer$StatusEffectFogModifier;",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void getFogModifier_(Entity entity, float tickDelta, CallbackInfoReturnable<StatusEffectFogModifier> info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).blindness.getValue()) {
         info.setReturnValue(null);
      }
   }

   @Shadow
   protected static StatusEffectFogModifier getFogModifier(Entity entity, float tickDelta) {
      return null;
   }

   @Inject(method = "getFogColor", at = @At("HEAD"), cancellable = true)
   private static void getFogColor_(
      Camera camera, float tickDelta, ClientWorld world, int clampedViewDistance, float skyDarkness, CallbackInfoReturnable<Vector4f> cir
   ) {
      if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).isEnabled()
         && ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).modifyFog.getValue()) {
         cir.cancel();
         CameraSubmersionType cameraSubmersionType = camera.getSubmersionType();
         Entity entity = camera.getFocusedEntity();
         float r;
         float s;
         float t;
         if (cameraSubmersionType == CameraSubmersionType.WATER) {
            long l = Util.getMeasuringTimeMs();
            int i = world.getBiome(BlockPos.ofFloored(camera.getPos())).value().getWaterFogColor();
            if (lastWaterFogColorUpdateTime < 0L) {
               waterFogColor = i;
               nextWaterFogColor = i;
               lastWaterFogColorUpdateTime = l;
            }

            int j = waterFogColor >> 16 & 0xFF;
            int k = waterFogColor >> 8 & 0xFF;
            int m = waterFogColor & 0xFF;
            int n = nextWaterFogColor >> 16 & 0xFF;
            int o = nextWaterFogColor >> 8 & 0xFF;
            int p = nextWaterFogColor & 0xFF;
            float f = MathHelper.clamp((float)(l - lastWaterFogColorUpdateTime) / 5000.0F, 0.0F, 1.0F);
            float g = MathHelper.lerp(f, (float)n, (float)j);
            float h = MathHelper.lerp(f, (float)o, (float)k);
            float q = MathHelper.lerp(f, (float)p, (float)m);
            r = g / 255.0F;
            s = h / 255.0F;
            t = q / 255.0F;
            if (waterFogColor != i) {
               waterFogColor = i;
               nextWaterFogColor = MathHelper.floor(g) << 16 | MathHelper.floor(h) << 8 | MathHelper.floor(q);
               lastWaterFogColorUpdateTime = l;
            }
         } else if (cameraSubmersionType == CameraSubmersionType.LAVA) {
            r = 0.6F;
            s = 0.1F;
            t = 0.0F;
            lastWaterFogColorUpdateTime = -1L;
         } else if (cameraSubmersionType == CameraSubmersionType.POWDER_SNOW) {
            r = 0.623F;
            s = 0.734F;
            t = 0.785F;
            lastWaterFogColorUpdateTime = -1L;
         } else {
            int i2 = 32;
            float u = 0.25F + 0.75F * i2 / 32.0F;
            u = 1.0F - (float)Math.pow(u, 0.25);
            int v = world.getSkyColor(camera.getPos(), tickDelta);
            float w = ColorHelper.getRedFloat(v);
            float x = ColorHelper.getGreenFloat(v);
            float y = ColorHelper.getBlueFloat(v);
            float z = 1.0F;
            BiomeAccess biomeAccess = world.getBiomeAccess();
            Vec3d vec3d = camera.getPos().subtract(2.0, 2.0, 2.0).multiply(0.25);
            Vec3d vec3d2 = CubicSampler.sampleColor(
               vec3d,
               (ix, j, k) -> world.getDimensionEffects().adjustFogColor(Vec3d.unpackRgb(biomeAccess.getBiomeForNoiseGen(ix, j, k).value().getFogColor()), z)
            );
            r = (float)vec3d2.getX();
            s = (float)vec3d2.getY();
            t = (float)vec3d2.getZ();
            if (i2 >= 4) {
               float f = MathHelper.sin(world.getSkyAngleRadians(tickDelta)) > 0.0F ? -1.0F : 1.0F;
               Vector3f vector3f = new Vector3f(f, 0.0F, 0.0F);
               float h = camera.getHorizontalPlane().dot(vector3f);
               if (h < 0.0F) {
                  h = 0.0F;
               }

               if (h > 0.0F && world.getDimensionEffects().isSunRisingOrSetting(world.getSkyAngle(tickDelta))) {
                  int aa = world.getDimensionEffects().getSkyColor(world.getSkyAngle(tickDelta));
                  h *= ColorHelper.getAlphaFloat(aa);
                  r = r * (1.0F - h) + ColorHelper.getRedFloat(aa) * h;
                  s = s * (1.0F - h) + ColorHelper.getGreenFloat(aa) * h;
                  t = t * (1.0F - h) + ColorHelper.getBlueFloat(aa) * h;
               }
            }

            r += (w - r) * u;
            s += (x - s) * u;
            t += (y - t) * u;
            float fx = world.getRainGradient(tickDelta);
            if (fx > 0.0F) {
               float g = 1.0F - fx * 0.5F;
               float hx = 1.0F - fx * 0.4F;
               r *= g;
               s *= g;
               t *= hx;
            }

            float g = world.getThunderGradient(tickDelta);
            if (g > 0.0F) {
               float hx = 1.0F - g * 0.5F;
               r *= hx;
               s *= hx;
               t *= hx;
            }

            lastWaterFogColorUpdateTime = -1L;
         }

         float ux = ((float)camera.getPos().y + 999.0F) * world.getLevelProperties().getHorizonShadingRatio();
         StatusEffectFogModifier statusEffectFogModifier = getFogModifier(entity, tickDelta);
         if (statusEffectFogModifier != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            ux = statusEffectFogModifier.applyColorModifier(
               livingEntity, livingEntity.getStatusEffect(statusEffectFogModifier.getStatusEffect()), ux, tickDelta
            );
         }

         if (ux < 1.0F && cameraSubmersionType != CameraSubmersionType.LAVA && cameraSubmersionType != CameraSubmersionType.POWDER_SNOW) {
            if (ux < 0.0F) {
               ux = 0.0F;
            }

            ux *= ux;
            r *= ux;
            s *= ux;
            t *= ux;
         }

         if (skyDarkness > 0.0F) {
            r = r * (1.0F - skyDarkness) + r * 0.7F * skyDarkness;
            s = s * (1.0F - skyDarkness) + s * 0.6F * skyDarkness;
            t = t * (1.0F - skyDarkness) + t * 0.6F * skyDarkness;
         }

         float wx;
         if (cameraSubmersionType == CameraSubmersionType.WATER) {
            if (entity instanceof ClientPlayerEntity) {
               wx = ((ClientPlayerEntity)entity).getUnderwaterVisibility();
            } else {
               wx = 1.0F;
            }
         } else if (entity instanceof LivingEntity livingEntity2
            && livingEntity2.hasStatusEffect(StatusEffects.NIGHT_VISION)
            && !livingEntity2.hasStatusEffect(StatusEffects.DARKNESS)) {
            wx = GameRenderer.getNightVisionStrength(livingEntity2, tickDelta);
         } else {
            wx = 0.0F;
         }

         if (r != 0.0F && s != 0.0F && t != 0.0F) {
            float xx = Math.min(1.0F / r, Math.min(1.0F / s, 1.0F / t));
            r = r * (1.0F - wx) + r * xx * wx;
            s = s * (1.0F - wx) + s * xx * wx;
            t = t * (1.0F - wx) + t * xx * wx;
         }

         cir.setReturnValue(new Vector4f(r, s, t, 1.0F));
      }
   }
}
