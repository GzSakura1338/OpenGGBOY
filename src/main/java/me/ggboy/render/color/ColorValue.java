package me.ggboy.render.color;

import java.awt.Color;
import lombok.Generated;
public class ColorValue {
   private Color color;
   private boolean syncWithClientColor;
   private boolean rainbow;

   @Generated
   public Color getColor() {
      return this.color;
   }

   @Generated
   public boolean isSyncWithClientColor() {
      return this.syncWithClientColor;
   }

   @Generated
   public void setColor(Color color) {
      this.color = color;
   }

   @Generated
   public void setRainbow(boolean flag) {
      this.rainbow = flag;
   }

   @Generated
   public boolean isRainbow() {
      return this.rainbow;
   }

   @Generated
   public void setSyncWithClientColor(boolean flag) {
      this.syncWithClientColor = flag;
   }

   @Generated
   public ColorValue(Color color, boolean flag, boolean flag2) {
      this.color = color;
      this.syncWithClientColor = flag;
      this.rainbow = flag2;
   }
}
