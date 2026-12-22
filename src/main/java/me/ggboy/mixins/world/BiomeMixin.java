package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.Atmosphere;
import me.ggboy.utils.world.WeatherType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome.Precipitation;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Biome.class)
public class BiomeMixin {
   @Shadow
   @Final
   private BiomeEffects effects;

   @Inject(method = "getFogColor", at = @At("HEAD"), cancellable = true)
   private void hookGetFogColor(CallbackInfoReturnable<Integer> cir) {
      if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).isEnabled()
         && ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).modifyFog.getValue()) {
         cir.cancel();
         cir.setReturnValue(((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).computeFogColor().getRGB());
      }
   }

   @Inject(method = "getPrecipitation", at = @At("HEAD"), cancellable = true)
   private void hookGetPrecipitation(BlockPos pos, int seaLevel, CallbackInfoReturnable<Precipitation> cir) {
      if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).isEnabled()
         && ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).modifyWeather.getValue()) {
         if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).weather2.getValue().equals(WeatherType.RAIN.name())) {
            cir.cancel();
            cir.setReturnValue(Precipitation.RAIN);
         } else if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).weather2.getValue().equals(WeatherType.SNOW.name())) {
            cir.cancel();
            cir.setReturnValue(Precipitation.SNOW);
         } else {
            cir.cancel();
            cir.setReturnValue(Precipitation.NONE);
         }
      }
   }
}
