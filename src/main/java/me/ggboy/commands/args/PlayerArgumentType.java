package me.ggboy.commands.args;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import me.ggboy.api.MinecraftAccess;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
public class PlayerArgumentType implements ArgumentType, MinecraftAccess {
   private static final PlayerArgumentType playerArgumentType = new PlayerArgumentType();
   private static final DynamicCommandExceptionType PLAYER_NOT_FOUND_EXCEPTION = new DynamicCommandExceptionType(
      arg -> Text.literal("Player list entry with name " + arg + " doesn't exist.")
   );
   private static final Collection collection = List.of("seasnail8169", "MineGame159");

   public PlayerListEntry parseEntry(StringReader stringReader) throws CommandSyntaxException {
      String readString = stringReader.readString();
      Iterator iterator = mc.getNetworkHandler().getPlayerList().iterator();

      while (iterator.hasNext()) {
         PlayerListEntry playerListEntry = (PlayerListEntry)iterator.next();
         if (Objects.equals(readString.toUpperCase(), playerListEntry.getProfile().getName().toUpperCase())) {
            if (playerListEntry != null) {
               return playerListEntry;
            }
            break;
         }
      }

      throw PLAYER_NOT_FOUND_EXCEPTION.create(readString);
   }

   public static PlayerArgumentType getPlayerArgumentType() {
      return playerArgumentType;
   }

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      return CommandSource.suggestMatching(mc.getNetworkHandler().getPlayerList().stream().map(arg -> arg.getProfile().getName()), suggestionsBuilder);
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseEntry(stringReader);
   }

   public static PlayerListEntry getPlayerEntry(CommandContext commandContext) {
      return (PlayerListEntry)commandContext.getArgument("player", PlayerListEntry.class);
   }

   public Collection getExamples() {
      return collection;
   }

   private PlayerArgumentType() {
   }
}
