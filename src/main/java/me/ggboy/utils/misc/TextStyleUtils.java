package me.ggboy.utils.misc;

import java.util.ArrayList;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.mixins.accessors.StyleAccessor;
import me.ggboy.mixins.accessors.TextColorAccessor;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.CustomColorFormat;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.StringIdentifiable;
public class TextStyleUtils {
   public static String[] COLOR_NAMES = new String[]{
      "White",
      "Black",
      "Blue",
      "Dark Blue",
      "Green",
      "Dark Green",
      "Aqua",
      "Dark Aqua",
      "Red",
      "Dark Red",
      "Light Purple",
      "Dark Purple",
      "Yellow",
      "Gold",
      "Gray",
      "Dark Gray",
      "Client",
      "Rainbow"
   };

   public static Style applyCustomColor(Style style, CustomColorFormat customColorFormat) {
      TextColor color = style.getColor();
      if (customColorFormat == CustomColorFormat.CLIENT) {
         color = TextColorAccessor.create(ColorUtil.getClientColor().getRGB(), "CLIENT");
      } else if (customColorFormat == CustomColorFormat.RAINBOW) {
         color = TextColorAccessor.create(ColorUtil.getClientColor().getRGB(), "RAINBOW");
      }

      return StyleAccessor.create(color, null, false, false, false, false, false, style.getClickEvent(), style.getHoverEvent(), style.getInsertion(), style.getFont());
   }

   public static List wrapText(String s, int i) {
      ArrayList list = new ArrayList();
      String[] strings = s.split(" ");
      String s2 = "";

      for (String s3 : strings) {
         if (GGBoyClient.fontManager.getStringWidth(s2) + GGBoyClient.fontManager.getStringWidth(s3) <= i) {
            s2 = s2 + s3 + " ";
         } else {
            list.add(s2);
            s2 = s3 + " ";
         }
      }

      if (GGBoyClient.fontManager.getStringWidth(s2) > 0) {
         list.add(s2);
      }

      return list;
   }

   public static StringIdentifiable parseFormatting(String s) {
      String toLowerCase = s.toLowerCase();
      switch (toLowerCase) {
         case "dark purple":
               return Formatting.DARK_PURPLE;
            
         case "dark aqua":
               return Formatting.DARK_AQUA;
            
         case "dark blue":
               return Formatting.DARK_BLUE;
            
         case "dark gray":
               return Formatting.DARK_GRAY;
            
         case "client":
               return CustomColorFormat.CLIENT;
            
         case "yellow":
               return Formatting.YELLOW;
            
         case "red":
               return Formatting.RED;
            
         case "aqua":
               return Formatting.AQUA;
            
         case "blue":
               return Formatting.BLUE;
            
         case "gold":
               return Formatting.GOLD;
            
         case "gray":
               return Formatting.GRAY;
            
         case "black":
               return Formatting.BLACK;
            
         case "green":
               return Formatting.GREEN;
            
         case "dark green":
               return Formatting.DARK_GREEN;
            
         case "rainbow":
               return CustomColorFormat.RAINBOW;
            
         case "light purple":
               return Formatting.LIGHT_PURPLE;
            
         case "dark red":
               return Formatting.DARK_RED;
            
      }

      return Formatting.WHITE;
   }

   public static String[] formatDuration(long l) {
      String s = String.format("%02d", l / 3600L);
      String s2 = String.format("%02d", l % 3600L / 60L);
      String s3 = String.format("%02d", l % 60L);
      return new String[]{s, s2, s3};
   }
}
