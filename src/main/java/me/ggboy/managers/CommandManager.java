package me.ggboy.managers;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.commands.ClientCommand;
import me.ggboy.commands.client.ConfigClientCommand;
import me.ggboy.commands.client.DefaultsClientCommand;
import me.ggboy.commands.client.DirectFlyClientCommand;
import me.ggboy.commands.client.FriendClientCommand;
import me.ggboy.commands.client.KitClientCommand;
import me.ggboy.commands.client.MessageClientCommand;
public class CommandManager implements MinecraftAccess {
   public static final CommandDispatcher dispatcher = new CommandDispatcher();
   public static final List<ClientCommand> clientCommands = new ArrayList<>();

   public CommandManager() {
      GGBoyClient.EVENT_BUS.subscribe(this);
      registerDefaults();
   }

   public static ClientCommand findClientCommand(String s) {
      for (ClientCommand clientCommand : clientCommands) {
         String name = clientCommand.getName();
         if (Objects.equals(s, name)) {
            return clientCommand;
         }
      }

      return null;
   }

   public static void execute(String s) throws CommandSyntaxException {
      dispatcher.execute(s, mc.getNetworkHandler().getCommandSource());
   }

   public String getPrefix() {
      return ".";
   }

   public static void register(ClientCommand clientCommand) {
      clientCommands.removeIf(arg -> arg.getName().equals(clientCommand.getName()));
      clientCommand.registerAll(dispatcher);
      clientCommands.add(clientCommand);
   }

   public static void registerDefaults() {
      register(new FriendClientCommand());
      register(new ConfigClientCommand());
      register(new DefaultsClientCommand());
      register(new KitClientCommand());
      register(new MessageClientCommand());
      register(new DirectFlyClientCommand());
      clientCommands.sort(Comparator.comparing(ClientCommand::getName));
   }
}
