package me.ggboy.gui.widgets;

import java.awt.Color;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.StringUtils;
public class ColorSettingWidget extends GuiWidget {
   private final ColorSetting colorSetting;
   private boolean expanded = false;
   private boolean hueHovered = false;
   private boolean svHovered = false;
   private boolean alphaHovered = false;
   private boolean copyHovered = false;
   private boolean pasteHovered = false;
   private boolean syncHovered = false;
   private boolean rainbowHovered = false;
   private boolean draggingHue = false;
   private boolean draggingSv = false;
   private boolean draggingAlpha = false;
   private int pickerSize;
   private int colorOffset = 0;
   private float[] hsb;

   @Generated
   public void setSyncHovered(boolean flag) {
      this.syncHovered = flag;
   }

   @Generated
   public void setCopyHovered(boolean flag) {
      this.copyHovered = flag;
   }

   public ColorSettingWidget(ColorSetting colorSetting, CategoryPanel categoryPanel, int i) {
      super(colorSetting, categoryPanel, i, colorSetting.getDescription());
      this.colorSetting = colorSetting;
      this.hsb = Color.RGBtoHSB(colorSetting.getColor().getRed(), colorSetting.getColor().getGreen(), colorSetting.getColor().getBlue(), null);
      this.pickerSize = categoryPanel.getWidth() - 16;
   }

   @Generated
   public void setHsb(float[] floats) {
      this.hsb = floats;
   }

   @Generated
   public void setDraggingHue(boolean flag) {
      this.draggingHue = flag;
   }

   private void applyHsbColor(float[] floats, int i) {
      Color color = new Color(Color.HSBtoRGB(floats[0], floats[1], floats[2]));
      this.colorSetting.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), i));
   }

   @Generated
   public void setSvHovered(boolean flag) {
      this.svHovered = flag;
   }

   @Generated
   public void setDraggingAlpha(boolean flag) {
      this.draggingAlpha = flag;
   }

   @Generated
   public boolean isDraggingAlpha() {
      return this.draggingAlpha;
   }

   @Generated
   public int getPickerSize() {
      return this.pickerSize;
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      Color BLACK = Color.BLACK;
      Color color = Color.getHSBColor(this.hsb[0], 1.0F, 1.0F);
      GGBoyClient.fontManager
         .drawString(context, StringUtils.capitalize(this.colorSetting.getDisplayName()), this.getX() + this.getMargin() + 1, this.getY() + 2, Color.WHITE);
      Render2DUtils.fillRect(
         context.getMatrices(),
         this.getX() + this.getWidth() - this.getPadding() - 9,
         this.getY() + 2,
         this.getX() + this.getWidth() - this.getPadding() - 1,
         this.getY() + this.getPanel().getHeaderHeight() - 3,
         ColorUtil.withAlpha(this.colorSetting.getColor(), 255)
      );
      Render2DUtils.drawVerticalLine(
         context.getMatrices(),
         this.getX() + this.getWidth() - this.getPadding() - 9,
         this.getY() + 2,
         this.getX() + this.getWidth() - this.getPadding() - 1,
         this.getY() + this.getPanel().getHeaderHeight() - 3,
         BLACK
      );
      if (this.expanded) {
         int i3 = this.getPanel().getHeaderHeight();
         int i4 = MathHelper.clamp(i - this.getX() - this.getPadding() - 1, 0, this.pickerSize);
         int i5 = MathHelper.clamp(i2 - this.getY() - i3, 0, this.pickerSize);
         float f2 = this.pickerSize * this.hsb[0];
         float f3 = this.pickerSize * this.hsb[1];
         float f4 = this.pickerSize * (1.0F - this.hsb[2]);
         float f5 = this.pickerSize * (this.colorSetting.getAlpha() / 255.0F);

         for (float f6 = 0.0F; f6 < this.pickerSize; f6 += 0.5F) {
            Render2DUtils.fillRect(
               context.getMatrices(),
               this.getX() + this.getWidth() - this.getPadding() - 9,
               this.getY() + i3 + f6,
               this.getX() + this.getWidth() - this.getPadding() - 1,
               this.getY() + i3 + f6 + 0.5F,
               Color.getHSBColor(f6 / this.pickerSize, 1.0F, 1.0F)
            );
         }

         Render2DUtils.drawVerticalLine(
            context.getMatrices(),
            this.getX() + this.getWidth() - this.getPadding() - 9,
            this.getY() + i3,
            this.getX() + this.getWidth() - this.getPadding() - 1,
            this.getY() + i3 + this.pickerSize,
            BLACK
         );
         this.hueHovered = this.isPointInRect(
            i,
            i2,
            this.getX() + this.getWidth() - this.getPadding() - 9,
            this.getY() + i3,
            this.getX() + this.getWidth() - this.getPadding() - 1,
            this.getY() + i3 + this.pickerSize
         );
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.getX() + this.getWidth() - this.getPadding() - 10,
            this.getY() + i3 + f2 - 1.5F,
            this.getX() + this.getWidth() - this.getPadding(),
            this.getY() + i3 + f2 + 1.5F,
            BLACK
         );
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.getX() + this.getWidth() - this.getPadding() - 9,
            this.getY() + i3 + f2 - 0.5F,
            this.getX() + this.getWidth() - this.getPadding() - 1,
            this.getY() + i3 + f2 + 0.5F,
            Color.WHITE
         );
         if (this.draggingHue) {
            this.hsb[0] = (float)i5 / this.pickerSize;
            float[] hsb = this.hsb;
            this.getClass();
            this.applyHsbColor(hsb, this.colorSetting.getAlpha());
         }

         Render2DUtils.drawHorizontalGradient(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getPadding() + 1 + this.pickerSize,
            this.getY() + i3 + this.pickerSize,
            Color.WHITE,
            color
         );
         Render2DUtils.drawVerticalGradient(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getPadding() + 1 + this.pickerSize,
            this.getY() + i3 + this.pickerSize,
            new Color(0, 0, 0, 0),
            Color.BLACK
         );
         Render2DUtils.drawVerticalLine(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getPadding() + 1 + this.pickerSize,
            this.getY() + i3 + this.pickerSize,
            BLACK
         );
         this.svHovered = this.isPointInRect(
            i,
            i2,
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getPadding() + 1 + this.pickerSize,
            this.getY() + i3 + this.pickerSize
         );
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1 + f3 - 1.5F,
            this.getY() + i3 + f4 - 1.5F,
            this.getX() + this.getPadding() + 1 + f3 + 1.5F,
            this.getY() + i3 + f4 + 1.5F,
            BLACK
         );
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1 + f3 - 0.5F,
            this.getY() + i3 + f4 - 0.5F,
            this.getX() + this.getPadding() + 1 + f3 + 0.5F,
            this.getY() + i3 + f4 + 0.5F,
            Color.WHITE
         );
         if (this.draggingSv) {
            this.hsb[1] = (float)i4 / this.pickerSize;
            this.hsb[2] = 1.0F - (float)i5 / this.pickerSize;
            float[] hsb2 = this.hsb;
            this.getClass();
            this.applyHsbColor(hsb2, this.colorSetting.getAlpha());
         }

         i3 += this.pickerSize + 2;
         Render2DUtils.drawHorizontalGradient(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getPadding() + 1 + this.pickerSize,
            this.getY() + i3 + 8,
            Color.BLACK,
            ColorUtil.withAlpha(this.colorSetting.getColor(), 255)
         );
         Render2DUtils.drawVerticalLine(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getPadding() + 1 + this.pickerSize,
            this.getY() + i3 + 8,
            BLACK
         );
         this.alphaHovered = this.isPointInRect(
            i,
            i2,
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getPadding() + 1 + this.pickerSize,
            this.getY() + i3 + 8
         );
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1 + f5 - 1.5F,
            this.getY() + i3 - 1,
            this.getX() + this.getPadding() + 1 + f5 + 1.5F,
            this.getY() + i3 + 9,
            BLACK
         );
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1 + f5 - 0.5F,
            this.getY() + i3,
            this.getX() + this.getPadding() + 1 + f5 + 0.5F,
            this.getY() + i3 + 8,
            Color.WHITE
         );
         if (this.draggingAlpha) {
            this.applyHsbColor(this.hsb, (int)(255.0F * i4 / this.pickerSize));
         }

         i3 += 10;
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getWidth() / 2.0F - 0.5F,
            this.getY() + i3 + this.getPanel().getHeaderHeight(),
            ClickGuiScreen.getThemeColor(this.getY(), 100)
         );
         GGBoyClient.fontManager
            .drawString(
               context,
               "Copy",
               this.getX() + this.getPadding() + this.getWidth() / 4 - 1 - GGBoyClient.fontManager.getStringWidth("Copy") / 2,
               this.getY() + i3 + 2,
               Color.WHITE
            );
         this.copyHovered = this.isPointInRect(
            i,
            i2,
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getWidth() / 2.0F - 0.5F,
            this.getY() + i3 + this.getPanel().getHeaderHeight()
         );
         Render2DUtils.fillRect(
            context.getMatrices(),
            this.getX() + this.getWidth() / 2.0F + 0.5F,
            this.getY() + i3,
            this.getX() + this.getWidth() - this.getPadding() - 1,
            this.getY() + i3 + this.getPanel().getHeaderHeight(),
            ClickGuiScreen.getThemeColor(this.getY(), 100)
         );
         GGBoyClient.fontManager
            .drawString(
               context,
               "Paste",
               this.getX() + this.getWidth() / 2 + this.getWidth() / 4 - 1 - GGBoyClient.fontManager.getStringWidth("Paste") / 2,
               this.getY() + i3 + 2,
               Color.WHITE
            );
         this.pasteHovered = this.isPointInRect(
            i,
            i2,
            this.getX() + this.getWidth() / 2.0F + 0.5F,
            this.getY() + i3,
            this.getX() + this.getWidth() - this.getPadding() - 1,
            this.getY() + i3 + this.getPanel().getHeaderHeight()
         );
         i3 += this.getPanel().getHeaderHeight() + 1;
         if (this.colorSetting.isSyncWithClientColor()) {
            Render2DUtils.fillRect(
               context.getMatrices(),
               this.getX() + this.getPadding() + 1,
               this.getY() + i3,
               this.getX() + this.getWidth() - this.getPadding() - 1,
               this.getY() + i3 + this.getPanel().getHeaderHeight(),
               ClickGuiScreen.getThemeColor(this.getY(), 100)
            );
         }

         GGBoyClient.fontManager
            .drawString(
               context, "Sync", this.getX() + this.getWidth() / 2 - GGBoyClient.fontManager.getStringWidth("Sync") / 2, this.getY() + i3 + 2, Color.WHITE
            );
         this.syncHovered = this.isPointInRect(
            i,
            i2,
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getWidth() - this.getPadding() - 1,
            this.getY() + i3 + this.getPanel().getHeaderHeight()
         );
         i3 += this.getPanel().getHeaderHeight() + 1;
         if (this.colorSetting.isRainbow()) {
            Render2DUtils.fillRect(
               context.getMatrices(),
               this.getX() + this.getPadding() + 1,
               this.getY() + i3,
               this.getX() + this.getWidth() - this.getPadding() - 1,
               this.getY() + i3 + this.getPanel().getHeaderHeight(),
               ClickGuiScreen.getThemeColor(this.getY(), 100)
            );
         }

         GGBoyClient.fontManager
            .drawString(
               context,
               "Rainbow",
               this.getX() + this.getWidth() / 2 - GGBoyClient.fontManager.getStringWidth("Rainbow") / 2,
               this.getY() + i3 + 2,
               Color.WHITE
            );
         this.rainbowHovered = this.isPointInRect(
            i,
            i2,
            this.getX() + this.getPadding() + 1,
            this.getY() + i3,
            this.getX() + this.getWidth() - this.getPadding() - 1,
            this.getY() + i3 + this.getPanel().getHeaderHeight()
         );
         i3 += this.getPanel().getHeaderHeight() + 1;
      }
   }

   @Generated
   public void setPickerSize(int i) {
      this.pickerSize = i;
   }

   @Generated
   public boolean isRainbowHovered() {
      return this.rainbowHovered;
   }

   @Override
   public int getHeight() {
      return this.expanded ? this.getPickerSize() + 71 : this.getPanel().getHeaderHeight();
   }

   @Generated
   public boolean isSyncHovered() {
      return this.syncHovered;
   }

   @Generated
   public boolean isAlphaHovered() {
      return this.alphaHovered;
   }

   @Generated
   public int getColorOffset() {
      return this.colorOffset;
   }

   @Generated
   public boolean isDraggingSv() {
      return this.draggingSv;
   }

   private void applyHsbWithCurrentAlpha(float[] floats) {
      this.applyHsbColor(floats, this.colorSetting.getAlpha());
   }

   @Generated
   public void setExpanded(boolean flag) {
      this.expanded = flag;
   }

   @Generated
   public void setColorOffset(int i) {
      this.colorOffset = i;
   }

   @Override
   public void mouseClicked(double d, double d2, int i) {
      if (this.isMouseOver(d, d2) && i == 1) {
         this.expanded = !this.expanded;
         this.playClickSound();
      }

      if (i == 0) {
         if (this.hueHovered) {
            this.draggingHue = true;
         }

         if (this.svHovered) {
            this.draggingSv = true;
         }

         if (this.alphaHovered) {
            this.draggingAlpha = true;
         }

         if (this.copyHovered) {
            GGBoyClient.clickGui.setColor(this.colorSetting.getColorValue().getColor());
            this.playClickSound();
         }

         if (this.pasteHovered && GGBoyClient.clickGui.getColor() != null) {
            this.colorSetting.setColor(GGBoyClient.clickGui.getColor());
            this.hsb = Color.RGBtoHSB(
               this.colorSetting.getColor().getRed(), this.colorSetting.getColor().getGreen(), this.colorSetting.getColor().getBlue(), null
            );
            this.playClickSound();
         }

         if (this.colorSetting != ((me.ggboy.modules.core.Color)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Color.class)).color && this.syncHovered) {
            this.colorSetting.setSyncWithClientColor(!this.colorSetting.isSyncWithClientColor());
            this.playClickSound();
         }

         if (this.rainbowHovered) {
            this.colorSetting.setRainbow(!this.colorSetting.isRainbow());
            this.playClickSound();
         }
      }
   }

   @Override
   public void mouseReleased(double d, double d2, int i) {
      this.draggingHue = false;
      this.draggingSv = false;
      this.draggingAlpha = false;
   }

   @Generated
   public boolean isSvHovered() {
      return this.svHovered;
   }

   @Generated
   @Override
   public Setting getSetting() {
      return this.getColorSetting();
   }

   @Generated
   public void setAlphaHovered(boolean flag) {
      this.alphaHovered = flag;
   }

   @Generated
   public void setPasteHovered(boolean flag) {
      this.pasteHovered = flag;
   }

   @Generated
   public void setDraggingSv(boolean flag) {
      this.draggingSv = flag;
   }

   @Override
   public boolean isMouseOver(double d, double d2) {
      return this.getX() + this.getPadding() <= d
         && this.getY() <= d2
         && this.getX() + this.getWidth() - this.getPadding() > d
         && this.getY() + this.getPanel().getHeaderHeight() > d2;
   }

   @Generated
   public float[] getHsb() {
      return this.hsb;
   }

   private boolean isPointInRect(double d, double d2, double d3, double d4, double d5, double d6) {
      return d3 <= d && d4 <= d2 && d5 > d && d6 > d2;
   }

   @Generated
   public boolean isExpanded() {
      return this.expanded;
   }

   @Generated
   public boolean isCopyHovered() {
      return this.copyHovered;
   }

   @Generated
   public boolean isPasteHovered() {
      return this.pasteHovered;
   }

   @Generated
   public void setRainbowHovered(boolean flag) {
      this.rainbowHovered = flag;
   }

   @Generated
   public boolean isDraggingHue() {
      return this.draggingHue;
   }

   @Generated
   public void setHueHovered(boolean flag) {
      this.hueHovered = flag;
   }

   @Generated
   public boolean isHueHovered() {
      return this.hueHovered;
   }

   @Generated
   public ColorSetting getColorSetting() {
      return this.colorSetting;
   }
}
