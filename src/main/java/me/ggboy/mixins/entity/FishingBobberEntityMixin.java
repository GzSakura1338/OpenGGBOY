package me.ggboy.mixins.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.movement.Velocity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(FishingBobberEntity.class)
public class FishingBobberEntityMixin implements MinecraftAccess {
   @WrapOperation(
      method = "handleStatus",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/FishingBobberEntity;pullHookedEntity(Lnet/minecraft/entity/Entity;)V")
   )
   private void pushOutOfBlocks(FishingBobberEntity instance, Entity entity, Operation<Void> original) {
      if (entity != mc.player
         || !((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).isEnabled()
         || !((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).noFishBob.getValue()) {
         original.call(instance, entity);
      }
   }
}
