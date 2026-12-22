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
import net.minecraft.command.CommandSource;
public class ConfigNameArgumentType implements ArgumentType {
   private static final ConfigNameArgumentType configNameArgumentType = new ConfigNameArgumentType();

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      File file = new File("GGBOY/Configs");
      ArrayList list = new ArrayList();
      if (!file.exists()) {
         return CommandSource.suggestMatching(list.stream(), suggestionsBuilder);
      } else {
         for (File file2 : file.listFiles()) {
            if (file2.isFile() && file2.getName().endsWith(".json")) {
               list.add(file2.getName().substring(0, file2.getName().lastIndexOf(".")));
            }
         }

         return CommandSource.suggestMatching(((List)list).stream(), suggestionsBuilder);
      }
   }

   public String parseConfigName(StringReader stringReader) throws CommandSyntaxException {
      return stringReader.readString();
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseConfigName(stringReader);
   }

   public static ConfigNameArgumentType getConfigNameArgumentType() {
      return configNameArgumentType;
   }
}
