package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.BlockPlaceEvent;
import me.ggboy.modules.core.AntiCheat;
import me.ggboy.modules.player.NoGhostBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
   @Shadow
   protected abstract BlockState getPlacementState(ItemPlacementContext itemPlacementContext);

   @Inject(method = "place(Lnet/minecraft/item/ItemPlacementContext;Lnet/minecraft/block/BlockState;)Z", at = @At("HEAD"), cancellable = true)
   private void onPlace(ItemPlacementContext context, BlockState state, CallbackInfoReturnable<Boolean> info) {
      if (context.getWorld().isClient) {
         BlockPlaceEvent event = BlockPlaceEvent.create(context.getBlockPos(), state.getBlock());
         GGBoyClient.EVENT_BUS.post(event);
         if (event.isCancelled()) {
            info.setReturnValue(true);
         }
      }
   }

   @ModifyVariable(
      method = "place(Lnet/minecraft/item/ItemPlacementContext;)Lnet/minecraft/util/ActionResult;",
      ordinal = 1,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z")
   )
   private BlockState modifyState(BlockState state, ItemPlacementContext context) {
      NoGhostBlocks noGhostBlocks = (NoGhostBlocks)GGBoyClient.moduleManager.getModule(NoGhostBlocks.class);
      return noGhostBlocks.isEnabled() && noGhostBlocks.placing.getValue() ? this.getPlacementState(context) : state;
   }

   @Inject(
      method = "place(Lnet/minecraft/item/ItemPlacementContext;)Lnet/minecraft/util/ActionResult;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;decrementUnlessCreative(ILnet/minecraft/entity/LivingEntity;)V"),
      cancellable = true
   )
   public void onPlace(ItemPlacementContext context, CallbackInfoReturnable<ActionResult> cir) {
      if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).noStackInfo.getValue()) {
         cir.cancel();
         cir.setReturnValue(ActionResult.SUCCESS);
      }
   }
}
