package me.ggboy.mixins.render;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.Particles;
import me.ggboy.utils.math.SharedRandom;
import net.minecraft.client.particle.AnimatedParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.particle.TotemParticle;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(TotemParticle.class)
public abstract class TotemParticleMixin extends AnimatedParticle {
   protected TotemParticleMixin(ClientWorld world, double x, double y, double z, SpriteProvider spriteProvider, float upwardsAcceleration) {
      super(world, x, y, z, spriteProvider, upwardsAcceleration);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void hookInit(
      ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteProvider spriteProvider, CallbackInfo ci
   ) {
      if (((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).isEnabled()
         && ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).totemEnable.getValue()) {
         int age = ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).times.getValue().intValue();
         this.maxAge = age + SharedRandom.getRandom().nextInt(12);
         Color color1 = ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).color1.getColorValue().getColor();
         Color color2 = ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).color2.getColorValue().getColor();
         if (SharedRandom.getRandom().nextInt(4) == 0) {
            this.setColor(color1.getRed() / 255.0F, color1.getGreen() / 255.0F, color1.getBlue() / 255.0F);
            this.setAlpha(color1.getAlpha() / 255.0F);
         } else {
            this.setColor(color2.getRed() / 255.0F, color2.getGreen() / 255.0F, color2.getBlue() / 255.0F);
            this.setAlpha(color2.getAlpha() / 255.0F);
         }
      }
   }
}
