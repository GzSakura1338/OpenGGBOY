package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.api.ducks.SpearingAccess;
import me.ggboy.modules.combat.SpearAura;
import me.ggboy.render.anim.KineticAnimations;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.state.ArmedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Environment(EnvType.CLIENT)
@Mixin(HeldItemFeatureRenderer.class)
public abstract class HeldItemFeatureRendererMixin {
   @Inject(
      method = "renderItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/ItemRenderState;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;II)V"
      )
   )
   private void onRenderItemSpear1(
      ArmedEntityRenderState entityState,
      ItemRenderState itemState,
      Arm arm,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumers,
      int light,
      CallbackInfo ci
   ) {
      if (entityState instanceof SpearingAccess acc
         && acc instanceof PlayerEntityRenderState pls
         && ((SpearAura)GGBoyClient.moduleManager.getModule(SpearAura.class)).spearModel.getValue()) {
         Arm spearHand = acc.getSpearingHand();
         if (spearHand != null && spearHand == arm) {
            ItemStack stack = acc.getSpearingItem();
            if (stack != null) {
               KineticAnimations.applyThirdPerson(entityState, matrices, ((PlayerEntityRenderState)entityState).itemUseTime, arm, stack);
            }
         }
      }
   }
}
