package me.ggboy.gui.widgets;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.render.Render2DUtils;
import me.ggboy.settings.BooleanSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
public class BooleanSettingWidget extends GuiWidget {
   private final BooleanSetting booleanSetting;

   public BooleanSettingWidget(BooleanSetting booleanSetting, CategoryPanel categoryPanel, int i) {
      super(booleanSetting, categoryPanel, i, booleanSetting.getDescription());
      this.booleanSetting = booleanSetting;
   }

   @Override
   public void mouseClicked(double d, double d2, int i) {
      if (this.isMouseOver(d, d2) && i == 0) {
         BooleanSetting booleanSetting = this.booleanSetting;
         boolean flag = !this.booleanSetting.getValue();
         booleanSetting.setValue(flag);
         this.playClickSound();
      }
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      if (this.booleanSetting.getValue()) {
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1,
            this.getY(),
            this.getX() + this.getWidth() - this.getPadding() - 1,
            this.getY() + this.getHeight() - 1,
            ClickGuiScreen.getThemeColor(this.getY(), 100)
         );
      }

      GGBoyClient.fontManager
         .drawString(
            context,
            (this.booleanSetting.getValue() ? "" : Formatting.GRAY) + StringUtils.capitalize(this.booleanSetting.getDisplayName()),
            this.getX() + this.getMargin() + 1,
            this.getY() + 2,
            Color.WHITE
         );
   }
}
