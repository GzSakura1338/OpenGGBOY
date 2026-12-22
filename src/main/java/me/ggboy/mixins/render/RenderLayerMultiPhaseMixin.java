package me.ggboy.mixins.render;

import me.ggboy.api.ducks.MultiPhaseAccess;
import net.minecraft.client.render.RenderLayer.MultiPhase;
import net.minecraft.client.render.RenderLayer.MultiPhaseParameters;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(MultiPhase.class)
public class RenderLayerMultiPhaseMixin implements MultiPhaseAccess {
   @Shadow
   @Final
   private MultiPhaseParameters phases;

   @Override
   public MultiPhaseParameters sydney$getParameters() {
      return this.phases;
   }
}
