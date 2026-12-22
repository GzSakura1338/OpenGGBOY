package me.ggboy.mixins.gui;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.Render2DEvent;
import me.ggboy.modules.core.HUD;
import me.ggboy.modules.misc.BetterChat;
import me.ggboy.modules.visuals.Crosshair;
import me.ggboy.modules.visuals.NoRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(InGameHud.class)
public class InGameHudMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(method = "render", at = @At("HEAD"))
   private void render(DrawContext context, RenderTickCounter tickCounter, CallbackInfo info) {
      if (!this.client.options.hudHidden) {
         GGBoyClient.EVENT_BUS.post(new Render2DEvent(context, tickCounter.getTickDelta(true)));
      }
   }

   @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
   private void renderStatusEffectOverlay(DrawContext context, RenderTickCounter tickCounter, CallbackInfo info) {
      if (GGBoyClient.moduleManager != null
         && ((HUD)GGBoyClient.moduleManager.getModule(HUD.class)).isEnabled()
         && ((HUD)GGBoyClient.moduleManager.getModule(HUD.class)).vanillaPotions.getValue().equalsIgnoreCase("Hide")) {
         info.cancel();
      }
   }

   @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
   private void renderPortalOverlay(DrawContext context, float nauseaStrength, CallbackInfo info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).portalOverlay.getValue()) {
         info.cancel();
      }
   }

   @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
   private void renderVignetteOverlay(DrawContext context, Entity entity, CallbackInfo info) {
      if (((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         && ((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).vignette.getValue()) {
         info.cancel();
      }
   }

   @WrapWithCondition(
      method = "renderMiscOverlays",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/InGameHud;renderOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/util/Identifier;F)V",
         ordinal = 0
      )
   )
   private boolean renderPumpkinOverlay(InGameHud instance, DrawContext context, Identifier texture, float opacity) {
      return !((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         || !((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).pumpkinOverlay.getValue();
   }

   @WrapWithCondition(
      method = "renderMiscOverlays",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/InGameHud;renderOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/util/Identifier;F)V",
         ordinal = 1
      )
   )
   private boolean renderSnowOverlay(InGameHud instance, DrawContext context, Identifier texture, float opacity) {
      return !((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).isEnabled()
         || !((NoRender)GGBoyClient.moduleManager.getModule(NoRender.class)).snowOverlay.getValue();
   }

   @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
   private void renderCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo info) {
      if (((Crosshair)GGBoyClient.moduleManager.getModule(Crosshair.class)).isEnabled()) {
         info.cancel();
      }
   }

   @Inject(method = "clear", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/ChatHud;clear(Z)V"), cancellable = true)
   private void onClear(CallbackInfo info) {
      if (((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).isEnabled()
         && ((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).keepHistory.getValue()) {
         info.cancel();
      }
   }
}
