package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.Atmosphere;
import net.minecraft.client.world.ClientWorld.Properties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Properties.class)
public class ClientWorldPropertiesMixin {
   @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
   private void getTimeOfDay(CallbackInfoReturnable<Long> info) {
      if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).isEnabled()
         && ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).modifyTime.getValue()) {
         info.setReturnValue(((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).time2.getValue().longValue() * 100L);
      }
   }
}
