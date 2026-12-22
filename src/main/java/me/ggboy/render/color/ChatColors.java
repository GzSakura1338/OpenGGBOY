package me.ggboy.render.color;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.core.Commands;
import me.ggboy.utils.misc.TextStyleUtils;
import net.minecraft.util.StringIdentifiable;
public class ChatColors {
   public static StringIdentifiable getPrimaryColor() {
      return TextStyleUtils.parseFormatting(((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).primaryMessageColor.getValue());
   }

   public static StringIdentifiable getSecondaryColor() {
      return TextStyleUtils.parseFormatting(((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).secondaryMessageColor.getValue());
   }
}
