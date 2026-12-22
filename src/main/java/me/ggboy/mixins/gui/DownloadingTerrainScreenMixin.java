package me.ggboy.mixins.gui;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.core.Menu;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.color.ColorUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen.WorldEntryReason;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(DownloadingTerrainScreen.class)
public class DownloadingTerrainScreenMixin extends Screen {
   @Shadow
   @Final
   private WorldEntryReason worldEntryReason;

   protected DownloadingTerrainScreenMixin(Text title) {
      super(title);
   }

   @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
   private void renderBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (this.worldEntryReason.equals(WorldEntryReason.OTHER)
         && ((Menu)GGBoyClient.moduleManager.getModule(Menu.class)).isEnabled()
         && ((Menu)GGBoyClient.moduleManager.getModule(Menu.class)).mainMenu2.getValue()) {
         Render2DUtils.fillRect(context.getMatrices(), 0.0F, 0.0F, this.width, this.height, new Color(25, 25, 25, 255));

         for (int i = 0; i < this.width; i++) {
            Color color = ColorUtil.rainbowColor(2L, 0.7F, 1.0F, 255, i * 5L);
            Render2DUtils.fillRect(context.getMatrices(), i, 0.0F, i + 1, 1.0F, color);
         }

         ci.cancel();
      }
   }
}
