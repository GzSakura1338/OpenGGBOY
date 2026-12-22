package me.ggboy.gui.widgets;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.managers.FontManager;
import me.ggboy.render.Render2DUtils;
import me.ggboy.settings.ModeSetting;
import me.ggboy.utils.player.BookEnchantment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.StringUtils;
public class ModeSettingWidget extends GuiWidget {
   private final ModeSetting modeSetting;
   private boolean expanded = false;

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      Render2DUtils.fillRect(
         context.getMatrices(),
         this.getX() + this.getPadding() + 1,
         this.getY(),
         this.getX() + this.getWidth() - this.getPadding() - 1,
         this.getY() + this.getPanel().getHeaderHeight() - 1,
         ClickGuiScreen.getThemeColor(this.getY(), 100)
      );
      Render2DUtils.fillRect(
         context.getMatrices(),
         this.getX() + this.getPadding() + 1,
         this.getY(),
         this.getX() + this.getPadding() + 2,
         this.getY() + this.getHeight() - 1,
         ClickGuiScreen.getThemeColor(this.getY(), 255)
      );
      Object value = this.modeSetting.isTranslateValues() ? BookEnchantment.valueOf(this.modeSetting.getValue()).displayName : this.modeSetting.getValue();
      FontManager fontManager = GGBoyClient.fontManager;
      String s = StringUtils.capitalize(this.modeSetting.getDisplayName());
      int i3 = this.getX() + this.getMargin() + 1;
      int i4 = this.getY() + 2;
      Color WHITE = Color.WHITE;
      int i5 = i4;
      int i6 = i3;
      String s2 = s;
      fontManager.drawString(context, s2, i6, i5, WHITE);
      GGBoyClient.fontManager
         .drawString(
            context,
            "" + Formatting.GRAY + value,
            this.getX() + this.getWidth() - this.getMargin() - 1 - GGBoyClient.fontManager.getStringWidth((String)value),
            this.getY() + 2,
            Color.WHITE
         );
      if (this.expanded) {
         int i7 = 0;

         for (Object obj : this.modeSetting.getModes()) {
            GGBoyClient.fontManager
               .drawString(
                  context,
                  "" + (this.modeSetting.getValue().equals(obj) ? "" : Formatting.GRAY)
                     + (this.modeSetting.isTranslateValues() ? BookEnchantment.valueOf((String)obj).displayName : obj),
                  this.getX() + this.getMargin() + 2,
                  this.getY() + this.getPanel().getHeaderHeight() + i7 + 2,
                  Color.WHITE
               );
            i7 += this.getPanel().getHeaderHeight();
         }
      }
   }

   public ModeSettingWidget(ModeSetting modeSetting, CategoryPanel categoryPanel, int i) {
      super(modeSetting, categoryPanel, i, modeSetting.getDescription());
      this.modeSetting = modeSetting;
   }

   @Override
   public int getHeight() {
      return this.getPanel().getHeaderHeight() + (this.expanded ? this.getPanel().getHeaderHeight() * this.modeSetting.getModes().size() : 0);
   }

   @Override
   public void mouseClicked(double d, double d2, int i) {
      if (this.isMouseOver(d, d2)) {
         if (i == 0) {
            int i2 = this.modeSetting.getModes().indexOf(this.modeSetting.getValue());
            if (++i2 > this.modeSetting.getModes().size() - 1) {
               i2 = 0;
            }

            this.modeSetting.setValue((String)this.modeSetting.getModes().get(i2));
            this.playClickSound();
         } else if (i == 1) {
            this.expanded = !this.expanded;
         }
      }

      if (this.expanded && this.isDropdownHovered(d, d2)) {
         int i3 = MathHelper.clamp(
            (int)(d2 - this.getY() - this.getPanel().getHeaderHeight()) / this.getPanel().getHeaderHeight(), 0, this.modeSetting.getModes().size() - 1
         );
         ModeSetting modeSetting = this.modeSetting;
         String s = (String)this.modeSetting.getModes().get(i3);
         modeSetting.setValue(s);
      }
   }

   @Override
   public boolean isMouseOver(double d, double d2) {
      return this.getX() + this.getPadding() <= d
         && this.getY() <= d2
         && this.getX() + this.getWidth() - this.getPadding() > d
         && this.getY() + this.getPanel().getHeaderHeight() > d2;
   }

   public boolean isDropdownHovered(double d, double d2) {
      int i = this.getPanel().getHeaderHeight() * this.modeSetting.getModes().size();
      return this.getX() + this.getPadding() <= d
         && this.getY() + this.getPanel().getHeaderHeight() <= d2
         && this.getX() + this.getWidth() - this.getPadding() > d
         && this.getY() + this.getPanel().getHeaderHeight() + i > d2;
   }
}
