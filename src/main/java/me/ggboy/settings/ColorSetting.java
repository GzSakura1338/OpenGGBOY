package me.ggboy.settings;

import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.core.Color;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
public class ColorSetting extends Setting {
   private ColorValue color;
   private final ColorValue defaultColor;

   @Generated
   public void setColorValue(ColorValue colorValue) {
      this.color = colorValue;
   }

   @Generated
   public ColorValue getColorValue() {
      return this.color;
   }

   public void reset() {
      this.color = new ColorValue(this.defaultColor.getColor(), this.defaultColor.isSyncWithClientColor(), this.defaultColor.isRainbow());
   }

   public ColorSetting(String s, String s2, ColorValue colorValue) {
      super(s, s, s2, new SettingVisibility());
      this.color = colorValue;
      this.defaultColor = new ColorValue(colorValue.getColor(), colorValue.isSyncWithClientColor(), colorValue.isRainbow());
   }

   public ColorSetting(String s, String s2, SettingVisibility settingVisibility, ColorValue colorValue) {
      super(s, s, s2, settingVisibility);
      this.color = colorValue;
      this.defaultColor = new ColorValue(colorValue.getColor(), colorValue.isSyncWithClientColor(), colorValue.isRainbow());
   }

   public boolean isRainbow() {
      return this.color.isRainbow();
   }

   public ColorSetting(String s, String s2, String s3, SettingVisibility settingVisibility, ColorValue colorValue) {
      super(s, s2, s3, settingVisibility);
      this.color = colorValue;
      this.defaultColor = new ColorValue(colorValue.getColor(), colorValue.isSyncWithClientColor(), colorValue.isRainbow());
   }

   public void setRainbow(boolean flag) {
      this.color.setRainbow(flag);
   }

   @Generated
   public ColorValue getDefaultColorValue() {
      return this.defaultColor;
   }

   public void setColor(java.awt.Color color) {
      this.color.setColor(color);
   }

   public ColorSetting(String s, String s2, String s3, ColorValue colorValue) {
      super(s, s2, s3, new SettingVisibility());
      this.color = colorValue;
      this.defaultColor = new ColorValue(colorValue.getColor(), colorValue.isSyncWithClientColor(), colorValue.isRainbow());
   }

   public java.awt.Color getColor() {
      if (this.isSyncWithClientColor()) {
         return ColorUtil.getClientColorWithAlpha(this.getAlpha());
      } else if (this.isRainbow()) {
         Class<Color> classValue = Color.class;
         return this == ((Color)GGBoyClient.moduleManager.getModule(classValue)).color ? ColorUtil.getClientRainbowColor(255) : ColorUtil.getClientRainbowColor(this.getAlpha());
      } else {
         return this == ((Color)GGBoyClient.moduleManager.getModule(Color.class)).color
            ? ColorUtil.withAlpha(this.color.getColor(), 255)
            : this.color.getColor();
      }
   }

   public int getAlpha() {
      return this.getColorValue().getColor().getAlpha();
   }

   public boolean isSyncWithClientColor() {
      return this.color.isSyncWithClientColor();
   }

   public void setSyncWithClientColor(boolean flag) {
      this.color.setSyncWithClientColor(flag);
   }
}
