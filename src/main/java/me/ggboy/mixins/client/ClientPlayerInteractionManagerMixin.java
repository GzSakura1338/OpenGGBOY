package me.ggboy.mixins.client;

import me.ggboy.GGBoyClient;
import me.ggboy.api.ducks.SyncSelectedAccess;
import me.ggboy.events.impl.AttackBlockEvent;
import me.ggboy.events.impl.AttackEntityEvent;
import me.ggboy.events.impl.AttackEntityPostEvent;
import me.ggboy.events.impl.BreakBlockEvent;
import me.ggboy.events.impl.BreakBlockGhostCheckEvent;
import me.ggboy.events.impl.ItemDesyncEvent;
import me.ggboy.modules.player.NoInteract;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin implements SyncSelectedAccess {
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   private int lastSelectedSlot;
   @Shadow
   private int blockBreakingCooldown;

   @Shadow
   private void syncSelectedSlot() {
      int i = this.client.player.getInventory().selectedSlot;
      if (i != this.lastSelectedSlot) {
         this.lastSelectedSlot = i;
         this.client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(this.lastSelectedSlot));
      }
   }

   @Inject(method = "attackBlock", at = @At("HEAD"), cancellable = true)
   private void attackBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> info) {
      AttackBlockEvent event = new AttackBlockEvent(pos, direction);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         info.setReturnValue(false);
      }
   }

   @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
   private void interactBlock(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult, CallbackInfoReturnable<ActionResult> info) {
      NoInteract noInteractModule = (NoInteract)GGBoyClient.moduleManager.getModule(NoInteract.class);
      if (noInteractModule.isEnabled()
         && noInteractModule.shouldAllowInteract()
         && noInteractModule.mode.getValue().equalsIgnoreCase("Disable")
         && WorldUtils.SHIFT_INTERACT_BLOCKS.contains(this.client.world.getBlockState(hitResult.getBlockPos()).getBlock())) {
         info.setReturnValue(ActionResult.FAIL);
      }
   }

   @Inject(
      method = "interactBlock",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;sendSequencedPacket(Lnet/minecraft/client/world/ClientWorld;Lnet/minecraft/client/network/SequencedPacketCreator;)V"
      )
   )
   private void interactBlock$BEFORE(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult, CallbackInfoReturnable<ActionResult> cir) {
      NoInteract noInteractModule = (NoInteract)GGBoyClient.moduleManager.getModule(NoInteract.class);
      if (!this.client.player.isSneaking()
         && noInteractModule.isEnabled()
         && noInteractModule.shouldAllowInteract()
         && noInteractModule.mode.getValue().equalsIgnoreCase("Sneak")
         && WorldUtils.SHIFT_INTERACT_BLOCKS.contains(this.client.world.getBlockState(hitResult.getBlockPos()).getBlock())) {
         this.client.player.networkHandler.sendPacket(new ClientCommandC2SPacket(this.client.player, Mode.PRESS_SHIFT_KEY));
      }
   }

   @Inject(
      method = "interactBlock",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;sendSequencedPacket(Lnet/minecraft/client/world/ClientWorld;Lnet/minecraft/client/network/SequencedPacketCreator;)V",
         shift = Shift.AFTER
      )
   )
   private void interactBlock$AFTER(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult, CallbackInfoReturnable<ActionResult> info) {
      NoInteract noInteractModule = (NoInteract)GGBoyClient.moduleManager.getModule(NoInteract.class);
      if (!this.client.player.isSneaking()
         && noInteractModule.isEnabled()
         && noInteractModule.shouldAllowInteract()
         && noInteractModule.mode.getValue().equalsIgnoreCase("Sneak")
         && WorldUtils.SHIFT_INTERACT_BLOCKS.contains(this.client.world.getBlockState(hitResult.getBlockPos()).getBlock())) {
         this.client.player.networkHandler.sendPacket(new ClientCommandC2SPacket(this.client.player, Mode.RELEASE_SHIFT_KEY));
      }
   }

   @Inject(method = "attackEntity", at = @At("HEAD"))
   private void attackEntity(PlayerEntity player, Entity target, CallbackInfo ci) {
      GGBoyClient.EVENT_BUS.post(new AttackEntityEvent(player, target));
   }

   @Inject(method = "attackEntity", at = @At("RETURN"))
   private void afterAttackEntity(PlayerEntity player, Entity target, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new AttackEntityPostEvent());
   }

   @Inject(method = "breakBlock", at = @At("HEAD"), cancellable = true)
   private void breakBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      BreakBlockEvent event = new BreakBlockEvent(pos);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         cir.setReturnValue(false);
      }

      BreakBlockGhostCheckEvent event1 = BreakBlockGhostCheckEvent.create(pos);
      GGBoyClient.EVENT_BUS.post(event1);
      if (event1.isCancelled()) {
         cir.setReturnValue(false);
      }
   }

   @Redirect(
      method = "interactBlockInternal",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getStackInHand(Lnet/minecraft/util/Hand;)Lnet/minecraft/item/ItemStack;"
      )
   )
   private ItemStack hookRedirectInteractBlockInternal$getStackInHand(ClientPlayerEntity entity, Hand hand) {
      if (hand.equals(Hand.OFF_HAND)) {
         return entity.getStackInHand(hand);
      } else {
         ItemDesyncEvent itemDesyncEvent = new ItemDesyncEvent();
         GGBoyClient.EVENT_BUS.post(itemDesyncEvent);
         return itemDesyncEvent.isCancelled() ? itemDesyncEvent.getStack() : entity.getStackInHand(Hand.MAIN_HAND);
      }
   }

   @Redirect(method = "interactBlockInternal", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isEmpty()Z", ordinal = 0))
   private boolean hookRedirectInteractBlockInternal$getMainHandStack(ItemStack instance) {
      ItemDesyncEvent itemDesyncEvent = new ItemDesyncEvent();
      GGBoyClient.EVENT_BUS.post(itemDesyncEvent);
      return itemDesyncEvent.isCancelled() ? itemDesyncEvent.getStack().isEmpty() : instance.isEmpty();
   }

   @Override
   public void meteor$syncSelected() {
      this.syncSelectedSlot();
   }
}
