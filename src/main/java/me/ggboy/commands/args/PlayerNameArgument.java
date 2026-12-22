package me.ggboy.commands.args;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import me.ggboy.api.MinecraftAccess;
import net.minecraft.command.CommandSource;
public class PlayerNameArgument implements ArgumentType, MinecraftAccess {
   private static final PlayerNameArgument playerNameArgument = new PlayerNameArgument();

   public String parseName(StringReader stringReader) throws CommandSyntaxException {
      return stringReader.readString();
   }

   public static PlayerNameArgument getPlayerNameArgument() {
      return playerNameArgument;
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseName(stringReader);
   }

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(mc.getNetworkHandler().getPlayerList().stream().map(arg -> arg.getProfile().getName()), suggestionsBuilder);
   }
}
