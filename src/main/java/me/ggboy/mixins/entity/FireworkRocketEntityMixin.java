package me.ggboy.mixins.entity;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.impl.EntityRotationVectorEvent;
import me.ggboy.events.impl.FireworkRotationEvent;
import me.ggboy.utils.math.SharedRandom;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(FireworkRocketEntity.class)
public class FireworkRocketEntityMixin implements MinecraftAccess {
   @Shadow
   private int life;

   @Inject(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/FireworkRocketEntity;updateRotation()V", shift = Shift.AFTER),
      cancellable = true
   )
   private void tick(CallbackInfo info) {
      FireworkRocketEntity entity = (FireworkRocketEntity)((Object) this);
      FireworkRotationEvent event = new FireworkRotationEvent(entity);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         info.cancel();
         if (this.life == 0 && !entity.isSilent()) {
            mc.world
               .playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.AMBIENT, 3.0F, 1.0F);
         }

         this.life++;
         if (mc.world.isClient && this.life % 2 < 2) {
            mc.world
               .addParticle(
                  ParticleTypes.FIREWORK,
                  entity.getX(),
                  entity.getY(),
                  entity.getZ(),
                  SharedRandom.getRandom().nextGaussian() * 0.05,
                  -entity.getVelocity().y * 0.5,
                  SharedRandom.getRandom().nextGaussian() * 0.05
               );
         }
      }
   }

   @Redirect(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"),
      require = 0
   )
   public Vec3d hook(LivingEntity instance) {
      EntityRotationVectorEvent event = EntityRotationVectorEvent.create(instance, instance.getYaw(), instance.getPitch());
      GGBoyClient.EVENT_BUS.post(event);
      return event.isCancelled() ? event.getRotationVector() : instance.getRotationVector();
   }
}
