package me.ggboy.commands.args;

import com.google.common.collect.Streams;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import me.ggboy.GGBoyClient;
import net.minecraft.command.CommandSource;
public class FriendArgument implements ArgumentType {
   private static final FriendArgument friendArgument = new FriendArgument();
   private static final Collection collection = List.of("seasnail8169", "MineGame159");

   private FriendArgument() {
   }

   public static FriendArgument getFriendArgument() {
      return friendArgument;
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parsePlayerName(stringReader);
   }

   public String parsePlayerName(StringReader stringReader) throws CommandSyntaxException {
      return stringReader.readString();
   }

   public Collection getExamples() {
      return collection;
   }

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(Streams.stream(GGBoyClient.friendManager.getList()), suggestionsBuilder);
   }
}
