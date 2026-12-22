package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.visuals.Particles;
import me.ggboy.utils.math.SharedRandom;
import net.minecraft.client.particle.EmitterParticle;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(EmitterParticle.class)
public class EmitterParticleMixin extends NoRenderParticle {
   @Mutable
   @Final
   @Shadow
   private int maxEmitterAge;
   @Mutable
   @Final
   @Shadow
   private ParticleEffect parameters;
   @Mutable
   @Final
   @Shadow
   private Entity entity;
   @Mutable
   @Shadow
   private int emitterAge;

   protected EmitterParticleMixin(ClientWorld clientWorld, double d, double e, double f) {
      super(clientWorld, d, e, f);
   }

   protected EmitterParticleMixin(ClientWorld clientWorld, double d, double e, double f, double g, double h, double i) {
      super(clientWorld, d, e, f, g, h, i);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   public void EmitterParticle(CallbackInfo ci) {
      if (this.entity == null || !this.entity.equals(MinecraftAccess.mc.player)) {
         if (((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).isEnabled()
            && ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).critEnable.getValue()
            && this.parameters.getType().equals(ParticleTypes.CRIT)) {
            this.maxEmitterAge = ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).critAge.getValue().intValue();
         }
      }
   }

   @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
   public void onTick(CallbackInfo ci) {
      if (this.entity == null || !this.entity.equals(MinecraftAccess.mc.player)) {
         if (((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).isEnabled()
            && ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).critEnable.getValue()
            && this.parameters.getType().equals(ParticleTypes.CRIT)) {
            ci.cancel();

            for (int i = 0; i < ((Particles)GGBoyClient.moduleManager.getModule(Particles.class)).critSize.getValue().intValue(); i++) {
               double d = SharedRandom.getRandom().nextFloat() * 2.0F - 1.0F;
               double e = SharedRandom.getRandom().nextFloat() * 2.0F - 1.0F;
               double f = SharedRandom.getRandom().nextFloat() * 2.0F - 1.0F;
               if (!(d * d + e * e + f * f > 1.0)) {
                  double g = this.entity.getBodyX(d / 4.0);
                  double h = this.entity.getBodyY(0.5 + e / 4.0);
                  double j = this.entity.getBodyZ(f / 4.0);
                  this.world.addParticle(this.parameters, g, h, j, d, e + 0.2, f);
               }
            }

            this.emitterAge++;
            if (this.emitterAge >= this.maxEmitterAge) {
               this.markDead();
            }
         }
      }
   }
}
