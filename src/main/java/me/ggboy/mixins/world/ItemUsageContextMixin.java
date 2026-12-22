package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.impl.ItemDesyncEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ItemUsageContext.class)
public final class ItemUsageContextMixin implements MinecraftAccess {
   @Inject(method = "getStack", at = @At("RETURN"), cancellable = true)
   public void hookGetStack(CallbackInfoReturnable<ItemStack> info) {
      ItemDesyncEvent itemDesyncEvent = new ItemDesyncEvent();
      GGBoyClient.EVENT_BUS.post(itemDesyncEvent);
      if (mc.player != null && ((ItemStack)info.getReturnValue()).equals(mc.player.getMainHandStack()) && itemDesyncEvent.isCancelled()) {
         info.setReturnValue(itemDesyncEvent.getStack());
      }
   }
}
