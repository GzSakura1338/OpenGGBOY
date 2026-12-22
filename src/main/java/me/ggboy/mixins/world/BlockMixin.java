package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.movement.IceSpeed;
import me.ggboy.modules.movement.NoSlow;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Block.class)
public class BlockMixin {
   @Inject(method = "getSlipperiness", at = @At("HEAD"), cancellable = true)
   private void getSlipperiness(CallbackInfoReturnable<Float> info) {
      if ((((Object) this) == Blocks.ICE || ((Object) this) == Blocks.PACKED_ICE || ((Object) this) == Blocks.BLUE_ICE || ((Object) this) == Blocks.FROSTED_ICE)
         && ((IceSpeed)GGBoyClient.moduleManager.getModule(IceSpeed.class)).isEnabled()) {
         info.setReturnValue(1.0F - 0.8F * ((IceSpeed)GGBoyClient.moduleManager.getModule(IceSpeed.class)).speed.getValue().floatValue());
      }

      if (((Object) this) == Blocks.SLIME_BLOCK
         && ((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).isEnabled()
         && ((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).slimeBlocks.getValue()) {
         info.setReturnValue(0.6F);
      }
   }
}
