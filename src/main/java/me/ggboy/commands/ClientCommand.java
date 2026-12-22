package me.ggboy.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.core.Commands;
import me.ggboy.utils.player.NameUtils;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.server.command.CommandManager;
public abstract class ClientCommand implements MinecraftAccess {
   protected static final CommandRegistryAccess REGISTRY_ACCESS = CommandManager.createRegistryAccess(BuiltinRegistries.createWrapperLookup());
   protected static final int commandType = 1;
   private final String name;
   private final String displayName;
   private final String description;
   private final List<String> list;

   public String formatUsage(String... value) {
      StringBuilder sb = new StringBuilder(this.toString());

      for (String s : value) {
         sb.append(' ').append(s);
      }

      return sb.toString();
   }

   protected static LiteralArgumentBuilder literal(String s) {
      return LiteralArgumentBuilder.literal(s);
   }

   public ClientCommand(String s, String s2, String... value) {
      this.name = s;
      this.displayName = NameUtils.capitalizeWords(s);
      this.description = s2;
      this.list = List.of(value);
   }

   public String getDescription() {
      return this.description;
   }

   public final void registerAll(CommandDispatcher commandDispatcher) {
      this.registerLiteral(commandDispatcher, this.name);
      Iterator iterator = this.list.iterator();

      while (iterator.hasNext()) {
         String s = (String)iterator.next();
         this.registerLiteral(commandDispatcher, s);
      }
   }

   public String toString() {
      return ((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).prefix.getValue() + this.name;
   }

   public void registerLiteral(CommandDispatcher commandDispatcher, String s) {
      LiteralArgumentBuilder literalArgumentBuilder = LiteralArgumentBuilder.literal(s);
      this.registerNodes(literalArgumentBuilder);
      commandDispatcher.register(literalArgumentBuilder);
   }

   protected static RequiredArgumentBuilder argument(String s, ArgumentType argumentType) {
      return RequiredArgumentBuilder.argument(s, argumentType);
   }

   public String getName() {
      return this.name;
   }

   public abstract void registerNodes(LiteralArgumentBuilder literalArgumentBuilder);

   public List getList() {
      return this.list;
   }
}
