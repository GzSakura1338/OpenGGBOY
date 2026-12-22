package me.ggboy.render.color;

import lombok.Generated;
import net.minecraft.util.StringIdentifiable;
public enum CustomColorFormat implements StringIdentifiable {
   CLIENT('z'),
   RAINBOW('y');

   private final char code;

   public String toString() {
      return "§" + this.code;
   }

   public String toLowerName() {
      return this.name().toLowerCase();
   }

   @Generated
   public char getCode() {
      return this.code;
   }

   public static CustomColorFormat byCode(char c) {
      char c2 = Character.toLowerCase(c);

      for (CustomColorFormat customColorFormat : values()) {
         if (customColorFormat.code == c2) {
            return customColorFormat;
         }
      }

      return null;
   }

   @Override
   public String asString() {
      return null;
   }

   private CustomColorFormat(char c) {
      this.code = c;
   }
}
