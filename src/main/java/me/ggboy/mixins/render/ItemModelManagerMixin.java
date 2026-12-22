package me.ggboy.mixins.render;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.ModelRenderEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Environment(EnvType.CLIENT)
@Mixin(ItemModelManager.class)
public class ItemModelManagerMixin {
   @ModifyExpressionValue(
      method = "Lnet/minecraft/client/item/ItemModelManager;update(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;")
   )
   public Object onItemModelOverride(Object original, @Local(argsOnly = true) ItemStack stack) {
      ModelRenderEvent modelRenderEvent = new ModelRenderEvent(stack, null);
      GGBoyClient.EVENT_BUS.post(modelRenderEvent);
      return !modelRenderEvent.isCancelled() && modelRenderEvent.getId() != null ? modelRenderEvent.getId() : original;
   }
}
