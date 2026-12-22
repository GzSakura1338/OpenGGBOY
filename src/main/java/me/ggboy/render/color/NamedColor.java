package me.ggboy.render.color;

import java.awt.Color;
import lombok.Generated;
public class NamedColor {
   public String name;
   public Color color;

   @Generated
   public NamedColor(String s, Color color) {
      this.name = s;
      this.color = color;
   }
}
