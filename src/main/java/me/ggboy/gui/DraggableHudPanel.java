package me.ggboy.gui;

import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.core.ClickGui;
import me.ggboy.render.Render2DUtils;
import me.ggboy.utils.misc.TextStyleUtils;
import net.minecraft.client.gui.DrawContext;
public class DraggableHudPanel {
   private String description = "";
   private int x;
   private int y;
   private int width;
   private int height;
   private int dragOffsetX = 0;
   private int dragOffsetY = 0;
   private int padding = 3;
   private boolean dragging = false;

   @Generated
   public int getDragOffsetY() {
      return this.dragOffsetY;
   }

   @Generated
   public void setDragOffsetY(int i) {
      this.dragOffsetY = i;
   }

   public DraggableHudPanel(int i, int i2, int i3, int i4) {
      this.x = i;
      this.y = i2;
      this.width = i3;
      this.height = i4;
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   @Generated
   public int getX() {
      return this.x;
   }

   @Generated
   public void setY(int i) {
      this.y = i;
   }

   @Generated
   public void setDescription(String s) {
      this.description = s;
   }

   @Generated
   public void setDragging(boolean flag) {
      this.dragging = flag;
   }

   @Generated
   public void setHeight(int i) {
      this.height = i;
   }

   @Generated
   public boolean isDragging() {
      return this.dragging;
   }

   @Generated
   public int getY() {
      return this.y;
   }

   @Generated
   public int getDragOffsetX() {
      return this.dragOffsetX;
   }

   @Generated
   public int getHeight() {
      return this.height;
   }

   public boolean isMouseOver(double d, double d2) {
      return this.x <= d && this.y <= d2 && this.x + this.width > d && this.y + this.height > d2;
   }

   @Generated
   public void setX(int i) {
      this.x = i;
   }

   @Generated
   public void setDragOffsetX(int i) {
      this.dragOffsetX = i;
   }

   @Generated
   public int getPadding() {
      return this.padding;
   }

   @Generated
   public int getWidth() {
      return this.width;
   }

   public void render(DrawContext context, int i, int i2, float f) {
      if (this.dragging) {
         this.setX(i - this.dragOffsetX);
         this.setY(i2 - this.dragOffsetY);
      }

      Render2DUtils.fillRect(
         context.getMatrices(),
         this.x,
         this.y,
         this.x + this.width,
         this.y + this.height,
         ClickGuiScreen.getThemeColor(this.y, 100)
      );
      GGBoyClient.fontManager.drawString(context, "Description", this.x + this.padding, this.y + 2, Color.WHITE);
      if (!this.description.isEmpty()) {
         List list = TextStyleUtils.wrapText(this.description, this.width - this.padding * 2);
         Color color = ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).color.getColor();
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.x,
            this.y + this.height,
            this.x + this.width,
            this.y + this.height + list.size() * GGBoyClient.fontManager.getFontHeight() + 4,
            ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).isRainbowEnabled()
               ? new Color(0, 0, 0, 100)
               : new Color((int)(color.getRed() * 0.3), (int)(color.getGreen() * 0.3), (int)(color.getBlue() * 0.3), 100)
         );
         int i3 = 0;

         for (Iterator iterator = list.iterator(); iterator.hasNext(); i3++) {
            String s = (String)iterator.next();
            GGBoyClient.fontManager
               .drawString(context, s, this.x + this.padding, this.y + this.height + 2 + GGBoyClient.fontManager.getFontHeight() * i3, Color.WHITE);
         }
      }
   }

   public void mouseReleased(double d, double d2, int i) {
      if (i == 0) {
         this.dragging = false;
      }
   }

   @Generated
   public void setPadding(int i) {
      this.padding = i;
   }

   public void mouseClicked(double d, double d2, int i) {
      if (this.isMouseOver(d, d2) && i == 0) {
         this.dragging = true;
         this.dragOffsetX = (int)(d - this.getX());
         this.dragOffsetY = (int)(d2 - this.getY());
      }
   }

   @Generated
   public void setWidth(int i) {
      this.width = i;
   }
}
