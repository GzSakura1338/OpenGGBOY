package me.ggboy.gui.widgets;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.KeyCodes;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
public class BindSettingWidget extends GuiWidget {
   private final BindSetting bindSetting;
   private boolean listening = false;

   public BindSettingWidget(BindSetting bindSetting, CategoryPanel categoryPanel, int i) {
      super(bindSetting, categoryPanel, i, bindSetting.getDescription());
      this.bindSetting = bindSetting;
   }

   @Override
   public void mouseClicked(double d, double d2, int i) {
      if (this.isMouseOver(d, d2)) {
         if (i == 0) {
            this.listening = true;
            this.playClickSound();
         } else {
            this.bindSetting.setKey(0);
         }

         if (this.listening && (i == 1 || i == 2 || i == 3 || i == 4)) {
            this.bindSetting.setKey(-i - 1);
            this.listening = false;
         }
      }
   }

   @Override
   public void keyPressed(int i, int i2, int i3) {
      if (this.listening) {
         if (i != 256 && i != 261) {
            this.bindSetting.setKey(i);
         } else {
            this.bindSetting.setKey(0);
         }

         this.listening = false;
      }
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      GGBoyClient.fontManager
         .drawString(context, StringUtils.capitalize(this.bindSetting.getDisplayName()), this.getX() + this.getMargin() + 1, this.getY() + 2, Color.WHITE);
      Object obj = this.listening ? "..." : KeyCodes.getKeyName(this.bindSetting.getKey());
      GGBoyClient.fontManager
         .drawString(
            context,
            "" + Formatting.GRAY + obj,
            this.getX() + this.getWidth() - this.getMargin() - 1 - GGBoyClient.fontManager.getStringWidth((String)obj),
            this.getY() + 2,
            Color.WHITE
         );
   }
}
