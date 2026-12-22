package me.ggboy.mixins.render;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.Particles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.FireworksSparkParticle.Explosion;
import net.minecraft.client.particle.FireworksSparkParticle.ExplosionFactory;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ExplosionFactory.class)
public class FireworksSparkParticleExplosionFactoryMixin {
   @Shadow
   private SpriteProvider spriteProvider;

   @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
   public void createExplosionParticles(
      SimpleParticleType simpleParticleType,
      ClientWorld clientWorld,
      double d,
      double e,
      double f,
      double g,
      double h,
      double i,
      CallbackInfoReturnable<Particle> ci
   ) {
      ci.cancel();
      Explosion explosion = new Explosion(clientWorld, d, e, f, g, h, i, MinecraftClient.getInstance().particleManager, this.spriteProvider);
      explosion.setAlpha(0.99F);
      if (((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).isEnabled()
         && ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).fireWorkEnable.getValue()) {
         Color fireColor = ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).fireWorkColor.getColorValue().getColor();
         explosion.setColor(fireColor.getRed() / 255.0F, fireColor.getGreen() / 255.0F, fireColor.getBlue() / 255.0F);
         explosion.setAlpha(fireColor.getAlpha() / 255.0F);
      }

      ci.setReturnValue(explosion);
   }
}
