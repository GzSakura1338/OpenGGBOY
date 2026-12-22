package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.Atmosphere;
import net.minecraft.world.biome.BiomeEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BiomeEffects.class)
public class BiomeEffectsMixin {
   @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
   private void hookGetSkyColor(CallbackInfoReturnable<Integer> cir) {
      if (((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).isEnabled()
         && ((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).modifySky.getValue()) {
         cir.setReturnValue(((Atmosphere)GGBoyClient.moduleManager.getModule(Atmosphere.class)).computeSkyColor().getRGB());
      }
   }
}
