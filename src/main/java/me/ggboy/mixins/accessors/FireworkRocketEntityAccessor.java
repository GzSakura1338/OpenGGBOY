package me.ggboy.mixins.accessors;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(FireworkRocketEntity.class)
public interface FireworkRocketEntityAccessor {
   @Accessor("shooter")
   LivingEntity hookGetShooter();

   @Invoker("wasShotByEntity")
   boolean hookWasShotByEntity();

   @Invoker("explodeAndRemove")
   void hookExplodeAndRemove(ServerWorld serverWorld);
}
