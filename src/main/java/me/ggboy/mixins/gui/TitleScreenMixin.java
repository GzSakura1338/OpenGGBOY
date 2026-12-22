package me.ggboy.mixins.gui;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen implements MinecraftAccess {
   @Shadow
   private boolean doBackgroundFade;
   @Shadow
   private float backgroundAlpha;
   @Shadow
   private long backgroundFadeStart;

   protected TitleScreenMixin(Text title) {
      super(title);
   }

   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)I"
      )
   )
   private void render$drawTextWithShadow(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo info) {
      if (!GGBoyClient.authState.equalsIgnoreCase("none")) {
         String primaryText = "";
         String secondaryText = "";
         Color color = Color.WHITE;
         if (GGBoyClient.authState.equalsIgnoreCase("update-available")) {
            secondaryText = "An update is available for Sydney.";
            primaryText = "Please restart the game to apply changes.";
            color = Color.ORANGE;
         }

         if (GGBoyClient.authState.equalsIgnoreCase("failed-connection")) {
            secondaryText = "Failed to connect to Sydney's servers.";
            primaryText = "Please make sure you have a working internet connection.";
            color = Color.RED;
         }

         if (GGBoyClient.authState.equalsIgnoreCase("failed")) {
            secondaryText = "Failed to update Sydney.";
            primaryText = "Please make sure the auto-updater is working properly.";
            color = Color.RED;
         }

         if (GGBoyClient.authState.equalsIgnoreCase("up-to-date")) {
            primaryText = "Sydney is on the latest version.";
         }

         if (!primaryText.isEmpty()) {
            float f = 1.0F;
            if (this.doBackgroundFade) {
               float g = (float)(Util.getMeasuringTimeMs() - this.backgroundFadeStart) / 2000.0F;
               if (g > 1.0F) {
                  this.doBackgroundFade = false;
                  this.backgroundAlpha = 1.0F;
               } else {
                  g = MathHelper.clamp(g, 0.0F, 1.0F);
                  f = MathHelper.clampedMap(g, 0.5F, 1.0F, 0.0F, 1.0F);
                  this.backgroundAlpha = MathHelper.clampedMap(g, 0.0F, 0.5F, 0.0F, 1.0F);
               }
            }

            int i = MathHelper.ceil(f * 255.0F) << 24;
            if ((i & -67108864) != 0) {
               if (!secondaryText.isEmpty()) {
                  context.drawTextWithShadow(
                     mc.textRenderer,
                     secondaryText,
                     this.width / 2 - mc.textRenderer.getWidth(secondaryText) / 2,
                     this.height - 30,
                     color.getRGB() | i
                  );
               }

               context.drawTextWithShadow(
                  mc.textRenderer, primaryText, this.width / 2 - mc.textRenderer.getWidth(primaryText) / 2, this.height - 20, color.getRGB() | i
               );
            }
         }
      }
   }
}
