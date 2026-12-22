package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.NoRender;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
   @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
   private void addParticle(
      ParticleEffect parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> info
   ) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).explosions.getValue()
         && parameters.getType() == ParticleTypes.EXPLOSION) {
         info.cancel();
      }

      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).totem.getValue()
         && parameters.getType() == ParticleTypes.TOTEM_OF_UNDYING) {
         info.cancel();
      }

      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).fireWork.getValue()
         && parameters.getType() == ParticleTypes.FIREWORK) {
         info.cancel();
      }

      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).effect.getValue()
         && (parameters.getType() == ParticleTypes.ENTITY_EFFECT || parameters.getType() == ParticleTypes.EFFECT)) {
         info.cancel();
      }

      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).nether.getValue()
         && (
            parameters.getType() == ParticleTypes.ASH
               || parameters.getType() == ParticleTypes.WHITE_ASH
               || parameters.getType() == ParticleTypes.WARPED_SPORE
               || parameters.getType() == ParticleTypes.CRIMSON_SPORE
         )) {
         info.cancel();
      }
   }
}
