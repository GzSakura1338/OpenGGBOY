package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.EntityModifier;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(Model.class)
public abstract class ModelMixin {
   @ModifyArgs(
      method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;II)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/Model;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"
      )
   )
   private void render$render(Args args) {
      if (((Object) this) instanceof EndCrystalEntityModel
         && ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).isEnabled()
         && ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).crystals2.getValue()) {
         args.set(4, ((EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class)).crystalColor.getColor().getRGB());
      }
   }
}
