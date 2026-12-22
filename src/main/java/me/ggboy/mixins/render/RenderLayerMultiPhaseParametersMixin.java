package me.ggboy.mixins.render;

import me.ggboy.api.ducks.MultiPhaseParametersAccess;
import net.minecraft.client.render.RenderLayer.MultiPhaseParameters;
import net.minecraft.client.render.RenderPhase.Target;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(MultiPhaseParameters.class)
public abstract class RenderLayerMultiPhaseParametersMixin implements MultiPhaseParametersAccess {
   @Shadow
   @Final
   private Target target;

   @Override
   public Target sydney$getTarget() {
      return this.target;
   }
}
