package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.combat.SpearAura;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Item.class)
public abstract class ItemMixin {
   @Inject(method = "getMaxUseTime", at = @At("RETURN"), cancellable = true)
   private void fixSpearUse2(ItemStack stack, LivingEntity user, CallbackInfoReturnable<Integer> cir) {
      int val = cir.getReturnValueI();
      if (val == 0
         && ((SpearAura)GGBoyClient.moduleManager.getModule(SpearAura.class)).spearModel.getValue()
         && ((SpearAura)GGBoyClient.moduleManager.getModule(SpearAura.class)).isSpearItem(stack)) {
         cir.setReturnValue(72000);
      }
   }
}
