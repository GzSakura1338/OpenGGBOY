package me.ggboy.gui.widgets;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.managers.FontManager;
import me.ggboy.settings.GroupSetting;
import net.minecraft.client.gui.DrawContext;
import org.apache.commons.lang3.StringUtils;
public class GroupSettingWidget extends GuiWidget {
   private final GroupSetting groupSetting;

   @Override
   public void mouseClicked(double d, double d2, int i) {
      if (this.isMouseOver(d, d2) && i == 1) {
         this.groupSetting.setExpanded(!this.groupSetting.isExpanded());
         this.playClickSound();
      }
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      GGBoyClient.fontManager
         .drawString(context, StringUtils.capitalize(this.groupSetting.getDisplayName()), this.getX() + this.getMargin() + 1, this.getY() + 2, Color.WHITE);
      FontManager fontManager = GGBoyClient.fontManager;
      String s = this.groupSetting.isExpanded() ? "-" : "+";
      int i3 = this.getX() + this.getWidth() - this.getMargin() - 1 - GGBoyClient.fontManager.getStringWidth(this.groupSetting.isExpanded() ? "-" : "+");
      int i4 = this.getY() + 2;
      Color WHITE = Color.WHITE;
      int i5 = i4;
      int i6 = i3;
      String s2 = s;
      fontManager.drawString(context, s2, i6, i5, WHITE);
   }

   public GroupSettingWidget(GroupSetting groupSetting, CategoryPanel categoryPanel, int i) {
      super(groupSetting, categoryPanel, i, groupSetting.getDescription());
      this.groupSetting = groupSetting;
   }
}
