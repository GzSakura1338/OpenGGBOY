package me.ggboy.commands.args;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import me.ggboy.GGBoyClient;
import net.minecraft.command.CommandSource;
public class KitNameArgumentType implements ArgumentType {
   private static final KitNameArgumentType kitNameArgumentType = new KitNameArgumentType();
   public static List list = new ArrayList();

   public static void refreshKitNames() {
      list.clear();
      File file = new File(GGBoyClient.kitManager.kitDirectory);
      if (file.exists()) {
         for (File file2 : file.listFiles()) {
            String name = file2.getName();
            if (name.endsWith("-active.json")) {
               list.add(name.substring(0, name.lastIndexOf("-active.json")));
            } else if (name.endsWith(".json")) {
               list.add(name.substring(0, name.lastIndexOf(".json")));
            }
         }
      }
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseKitName(stringReader);
   }

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      refreshKitNames();
      return CommandSource.suggestMatching(list.stream(), suggestionsBuilder);
   }

   public String parseKitName(StringReader stringReader) throws CommandSyntaxException {
      return stringReader.readString();
   }

   private KitNameArgumentType() {
   }

   public static KitNameArgumentType getKitNameArgumentType() {
      return kitNameArgumentType;
   }
}
