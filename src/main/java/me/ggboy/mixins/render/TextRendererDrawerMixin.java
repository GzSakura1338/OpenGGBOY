package me.ggboy.mixins.render;

import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.core.Font;
import net.minecraft.client.font.BakedGlyph.DrawnGlyph;
import net.minecraft.client.font.BitmapFont;
import net.minecraft.client.font.Glyph;
import net.minecraft.client.font.TextRenderer.Drawer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(Drawer.class)
public class TextRendererDrawerMixin {
   @Shadow
   @Final
   private List<DrawnGlyph> glyphs;

   @Redirect(method = "accept", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/font/Glyph;getShadowOffset()F"))
   private float getShadowOffset(Glyph instance) {
      return GGBoyClient.moduleManager != null
            && ((Font)GGBoyClient.moduleManager.getModule(Font.class)).isEnabled()
            && !((Font)GGBoyClient.moduleManager.getModule(Font.class)).shadowMode.getValue().equalsIgnoreCase("Default")
            && this.glyphs instanceof BitmapFont
         ? GGBoyClient.fontManager.getShadowOffset()
         : instance.getShadowOffset();
   }
}
