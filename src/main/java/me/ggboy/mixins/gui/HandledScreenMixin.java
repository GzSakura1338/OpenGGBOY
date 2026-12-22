package me.ggboy.mixins.gui;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.misc.ShulkerInfo;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin implements MinecraftAccess {
   @Shadow
   @Nullable
   protected Slot focusedSlot;

   @Inject(method = "render", at = @At("TAIL"))
   private void render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      ShulkerInfo shulkerInfoModule = (ShulkerInfo)GGBoyClient.moduleManager.getModule(ShulkerInfo.class);
      if (shulkerInfoModule.isEnabled()) {
         if (this.focusedSlot != null
            && !this.focusedSlot.getStack().isEmpty()
            && mc.player.playerScreenHandler.getCursorStack().isEmpty()
            && shulkerInfoModule.hasContainerItems(this.focusedSlot.getStack())) {
            shulkerInfoModule.renderContainerPreview(context, mouseX, mouseY, this.focusedSlot.getStack());
         }
      }
   }

   @Inject(method = "drawMouseoverTooltip", at = @At("HEAD"), cancellable = true)
   private void drawMouseoverTooltip(DrawContext drawContext, int x, int y, CallbackInfo ci) {
      ShulkerInfo shulkerInfoModule = (ShulkerInfo)GGBoyClient.moduleManager.getModule(ShulkerInfo.class);
      if (shulkerInfoModule.isEnabled()) {
         if (this.focusedSlot != null
            && !this.focusedSlot.getStack().isEmpty()
            && mc.player.playerScreenHandler.getCursorStack().isEmpty()
            && shulkerInfoModule.hasContainerItems(this.focusedSlot.getStack())) {
            ci.cancel();
         }
      }
   }
}
