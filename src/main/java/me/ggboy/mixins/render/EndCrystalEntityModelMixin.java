package me.ggboy.mixins.render;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.EntityModifier;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(EndCrystalEntityModel.class)
public class EndCrystalEntityModelMixin {
   @Shadow
   @Final
   public ModelPart cube;
   @Shadow
   @Final
   public ModelPart outerGlass;
   @Shadow
   @Final
   public ModelPart innerGlass;

   @ModifyExpressionValue(
      method = "setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;age:F", ordinal = 0)
   )
   private float modifySpeed(float original) {
      return ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).isEnabled()
            && ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).crystals2.getValue()
         ? original * ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).crystalSpeed.getValue().floatValue()
         : original;
   }

   @Inject(method = "setAngles", at = @At("HEAD"))
   private void setAngles(EndCrystalEntityRenderState endCrystalEntityRenderState, CallbackInfo ci) {
      if (((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).isEnabled()
         && ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).crystals2.getValue()) {
         if (((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).cube.getValue()) {
            this.cube.visible = true;
         } else {
            this.cube.visible = false;
         }

         if (((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).inner.getValue()) {
            this.innerGlass.visible = true;
         } else {
            this.innerGlass.visible = false;
         }

         if (((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).outer.getValue()) {
            this.outerGlass.visible = true;
         } else {
            this.outerGlass.visible = false;
         }
      }
   }
}
