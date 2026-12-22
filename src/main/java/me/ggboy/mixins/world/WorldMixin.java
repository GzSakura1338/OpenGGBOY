package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.visuals.Atmosphere;
import me.ggboy.utils.world.WeatherType;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(World.class)
public class WorldMixin implements MinecraftAccess {
   @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
   public void getRainGradient(float delta, CallbackInfoReturnable<Float> cir) {
      if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).isEnabled()
         && ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).modifyWeather.getValue()
         && mc.world != null
         && mc.world.getDimension().bedWorks()) {
         if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).weather2.getValue().equals(WeatherType.NONE.name())) {
            cir.setReturnValue(0.0F);
            cir.cancel();
         } else {
            cir.setReturnValue(((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).strength.getValue().floatValue());
            cir.cancel();
         }
      }
   }
}
