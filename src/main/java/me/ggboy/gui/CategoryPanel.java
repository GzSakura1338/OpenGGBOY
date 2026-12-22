package me.ggboy.gui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.widgets.GuiWidget;
import me.ggboy.gui.widgets.ModuleButton;
import me.ggboy.gui.widgets.RegistryListSettingWidget;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.core.ClickGui;
import me.ggboy.render.Render2DUtils;
import net.minecraft.client.gui.DrawContext;
public class CategoryPanel {
   private final ModuleCategory moduleCategory;
   private int x;
   private int y;
   private int width;
   private int headerHeight;
   private int totalHeight;
   private int dragOffsetX = 0;
   private int dragOffsetY = 0;
   private int textPadding = 3;
   public boolean expanded = true;
   public boolean dragging = false;
   public boolean hovered = false;
   private final ArrayList<GuiWidget> guiWidgets = new ArrayList<>();

   @Generated
   public int getDragOffsetX() {
      return this.dragOffsetX;
   }

   @Generated
   public boolean isHovered() {
      return this.hovered;
   }

   public boolean isMouseOver(double d, double d2) {
      return this.x <= d && this.y <= d2 && this.x + this.width > d && this.y + this.headerHeight > d2;
   }

   @Generated
   public int getY() {
      return this.y;
   }

   @Generated
   public int getWidth() {
      return this.width;
   }

   @Generated
   public void setTotalHeight(int i) {
      this.totalHeight = i;
   }

   @Generated
   public int getX() {
      return this.x;
   }

   @Generated
   public int getHeaderHeight() {
      return this.headerHeight;
   }

   @Generated
   public int getDragOffsetY() {
      return this.dragOffsetY;
   }

   public void render(DrawContext context, int i, int i2, float f) {
      if (this.dragging) {
         this.setX(i - this.dragOffsetX);
         this.setY(i2 - this.dragOffsetY);
      }

      this.totalHeight = this.headerHeight;
      if (this.expanded) {
         this.totalHeight++;
         Iterator iterator = this.guiWidgets.iterator();

         while (iterator.hasNext()) {
            GuiWidget guiWidget = (GuiWidget)iterator.next();
            guiWidget.setX(this.x);
            guiWidget.setY(this.y + this.totalHeight);
            this.totalHeight = this.totalHeight + guiWidget.getHeight();
            if (guiWidget instanceof ModuleButton arg && arg.isExpanded()) {
               for (GuiWidget guiWidget2 : (Iterable<GuiWidget>) (arg.getGuiWidgets())) {
                  guiWidget2.getSetting().getVisibility().update();
                  guiWidget2.setActive(guiWidget2.getSetting().getVisibility().isVisible());
                  if (guiWidget2.isActive()) {
                     guiWidget2.setX(this.x);
                     guiWidget2.setY(this.y + this.totalHeight);
                     this.totalHeight = this.totalHeight + guiWidget2.getHeight();
                  }
               }
            }
         }
      }

      if (!this.hovered) {
         Color color = ClickGuiScreen.getThemeColor(this.y, 230);
         Color color2 = ClickGuiScreen.getOutlineColor(this.y, 230);
         Render2DUtils.fillRect(context.getMatrices(), this.x, this.y, this.x + this.width, this.y + this.headerHeight, color);
         Render2DUtils.drawVerticalLine(context.getMatrices(), this.x, this.y, this.x + this.width, this.y + this.headerHeight, color2);
         GGBoyClient.fontManager.drawString(context, this.moduleCategory.getDisplayName(), this.x + this.textPadding, this.y + 2, this.getContrastTextColor(color));
      }

      if (this.expanded) {
         Color color3 = ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).color.getColor();
         Color color4 = ClickGuiScreen.getOutlineColor(this.y, 155);
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.x,
            this.y + this.headerHeight,
            this.x + this.width,
            this.y + this.totalHeight + 1,
            ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).isRainbowEnabled()
               ? new Color(0, 0, 0, 100)
               : new Color((int)(color3.getRed() * 0.3), (int)(color3.getGreen() * 0.3), (int)(color3.getBlue() * 0.3), 100)
         );
         Render2DUtils.drawVerticalLine(
            context.getMatrices(),
            this.x,
            this.y + this.headerHeight,
            this.x + this.width,
            this.y + this.totalHeight + 1,
            ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).isRainbowEnabled() ? new Color(0, 0, 0, 100) : color4
         );

         for (GuiWidget guiWidget3 : this.guiWidgets) {
            guiWidget3.render(context, i, i2, f);
         }
      }
   }

   public void mouseDragged(double d, double d2, int i, double d3, double d4) {
      for (GuiWidget guiWidget : this.guiWidgets) {
         guiWidget.mouseDragged(d, d2, i, d3, d4);
      }
   }

   public void charTyped(char c, int i) {
      if (this.expanded) {
         for (GuiWidget guiWidget : this.guiWidgets) {
            guiWidget.charTyped(c, i);
         }
      }
   }

   @Generated
   public boolean isDragging() {
      return this.dragging;
   }

   @Generated
   public void setHeaderHeight(int i) {
      this.headerHeight = i;
   }

   @Generated
   public void setTextPadding(int i) {
      this.textPadding = i;
   }

   @Generated
   public void setExpanded(boolean flag) {
      this.expanded = flag;
   }

   @Generated
   public int getTotalHeight() {
      return this.totalHeight;
   }

   @Generated
   public void setDragOffsetX(int i) {
      this.dragOffsetX = i;
   }

   @Generated
   public ModuleCategory getModuleCategory() {
      return this.moduleCategory;
   }

   @Generated
   public void setDragging(boolean flag) {
      this.dragging = flag;
   }

   @Generated
   public boolean isExpanded() {
      return this.expanded;
   }

   @Generated
   public ArrayList getGuiWidgets() {
      return this.guiWidgets;
   }

   @Generated
   public void setY(int i) {
      this.y = i;
   }

   @Generated
   public void setHovered(boolean flag) {
      this.hovered = flag;
   }

   public Color getContrastTextColor(Color color) {
      double d = color.getRed() * 0.299 + color.getGreen() * 0.587 + color.getBlue() * 0.114;
      return d > 128.0 ? Color.BLACK : Color.WHITE;
   }

   public void mouseScrolled(double d, double d2, double d3, double d4) {
      if (this.x <= d && this.x + this.width > d) {
         Iterator iterator = this.guiWidgets.iterator();

         while (iterator.hasNext()) {
            GuiWidget guiWidget = (GuiWidget)iterator.next();
            if (guiWidget instanceof ModuleButton arg && arg.isExpanded()) {
               for (GuiWidget guiWidget2 : (Iterable<GuiWidget>) (arg.getGuiWidgets().stream().filter(arg2 -> arg2 instanceof RegistryListSettingWidget).toList())) {
                  if (guiWidget2 instanceof RegistryListSettingWidget arg3 && arg3.isMouseOverDropdown(d, d2)) {
                     outerLoop:
                     while (true) {
                        arg3.mouseScrolled(d, d2, d3, d4);

                        while (iterator.hasNext()) {
                           guiWidget = (GuiWidget)iterator.next();
                           if (guiWidget instanceof ModuleButton arg4 && arg4.isExpanded()) {
                              for (GuiWidget guiWidget3 : (Iterable<GuiWidget>) (arg4.getGuiWidgets().stream().filter(arg2 -> arg2 instanceof RegistryListSettingWidget).toList())) {
                                 if (guiWidget3 instanceof RegistryListSettingWidget arg5 && arg5.isMouseOverDropdown(d, d2)) {
                                    continue outerLoop;
                                 }
                              }
                           }
                        }

                        return;
                     }
                  }
               }
            }
         }

         if (d4 < 0.0) {
            this.setY(this.getY() - ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).scrollSpeed.getValue().intValue());
         } else if (d4 > 0.0) {
            this.setY(this.getY() + ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).scrollSpeed.getValue().intValue());
         }
      }
   }

   @Generated
   public int getTextPadding() {
      return this.textPadding;
   }

   public void mouseClicked(double d, double d2, int i) {
      if (this.isMouseOver(d, d2)) {
         if (i == 0) {
            this.dragging = true;
            this.dragOffsetX = (int)(d - this.getX());
            this.dragOffsetY = (int)(d2 - this.getY());
         } else if (i == 1) {
            this.expanded = !this.expanded;
         }
      }

      if (this.expanded) {
         for (GuiWidget guiWidget : this.guiWidgets) {
            guiWidget.mouseClicked(d, d2, i);
         }
      }
   }

   public CategoryPanel(ModuleCategory moduleCategory, int i, int i2, int i3, int i4) {
      this.moduleCategory = moduleCategory;
      this.x = i;
      this.y = i2;
      this.width = i3;
      this.headerHeight = i4;

      for (Module module : (Iterable<Module>) (GGBoyClient.moduleManager.getModulesByCategory(moduleCategory))) {
         ArrayList guiWidgets = this.guiWidgets;
         ModuleButton moduleButton = new ModuleButton(module, this, i4);
         guiWidgets.add(moduleButton);
      }
   }

   public void keyPressed(int i, int i2, int i3) {
      if (this.expanded) {
         Iterator iterator = this.guiWidgets.iterator();

         while (iterator.hasNext()) {
            GuiWidget guiWidget = (GuiWidget)iterator.next();
            guiWidget.keyPressed(i, i2, i3);
         }
      }
   }

   @Generated
   public void setWidth(int i) {
      this.width = i;
   }

   public void mouseReleased(double d, double d2, int i) {
      if (i == 0) {
         this.dragging = false;
      }

      Iterator iterator = this.guiWidgets.iterator();

      while (iterator.hasNext()) {
         GuiWidget guiWidget = (GuiWidget)iterator.next();
         guiWidget.mouseReleased(d, d2, i);
      }
   }

   @Generated
   public void setDragOffsetY(int i) {
      this.dragOffsetY = i;
   }

   @Generated
   public void setX(int i) {
      this.x = i;
   }
}
