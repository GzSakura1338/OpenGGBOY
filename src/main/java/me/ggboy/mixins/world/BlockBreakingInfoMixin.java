package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.BlockBreakingInfoEvent;
import net.minecraft.entity.player.BlockBreakingInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BlockBreakingInfo.class)
public class BlockBreakingInfoMixin {
   @Inject(method = "compareTo(Lnet/minecraft/entity/player/BlockBreakingInfo;)I", at = @At("HEAD"))
   private void compareTo(BlockBreakingInfo blockBreakingInfo, CallbackInfoReturnable<Integer> cir) {
      GGBoyClient.EVENT_BUS.post(new BlockBreakingInfoEvent(blockBreakingInfo.getActorId(), blockBreakingInfo.getPos()));
   }
}
