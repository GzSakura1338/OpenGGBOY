package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.EntityAddEvent;
import me.ggboy.events.impl.EntityRemoveEvent;
import me.ggboy.modules.visuals.Atmosphere;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
   @Shadow
   @Nullable
   public abstract Entity getEntityById(int i);

   @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
   private void getSkyColor(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> info) {
      if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).isEnabled()
         && ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).modifySky.getValue()) {
         info.setReturnValue(((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).computeSkyColor().getRGB());
      }
   }

   @Inject(method = "addEntity", at = @At("HEAD"))
   private void addEntity(Entity entity, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new EntityAddEvent(entity));
   }

   @Inject(method = "removeEntity", at = @At("HEAD"))
   private void onRemoveEntity(int entityId, RemovalReason removalReason, CallbackInfo info) {
      if (this.getEntityById(entityId) != null) {
         GGBoyClient.EVENT_BUS.post(new EntityRemoveEvent(this.getEntityById(entityId)));
      }
   }
}
