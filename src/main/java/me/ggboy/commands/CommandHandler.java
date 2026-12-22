package me.ggboy.commands;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.impl.ModuleCommand;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ChatMessageSendEvent;
import me.ggboy.modules.Module;
import org.reflections.Reflections;
public class CommandHandler {
   private final ArrayList<Command> commands = new ArrayList<>();
   private String prefix = ".";

   @Generated
   public String getPrefix() {
      return this.prefix;
   }

   public void dispatch(String s2) {
      int i = this.prefix.length();
      String[] strings = s2.substring(i).split(" ");
      if (strings.length > 0) {
         Iterator iterator = this.commands.iterator();

         while (iterator.hasNext()) {
            Command command2 = (Command)iterator.next();
            String name = command2.getName();
            if (Objects.equals(strings[0].toUpperCase(), name.toUpperCase()) || command2.getAliases().contains(strings[0].toLowerCase())) {
               while (true) {
                  command2.execute((String[])Arrays.copyOfRange(strings, 1, strings.length));

                  do {
                     if (!iterator.hasNext()) {
                        return;
                     }

                     command2 = (Command)iterator.next();
                     name = command2.getName();
                  } while (!Objects.equals(strings[0].toUpperCase(), name.toUpperCase()) && !command2.getAliases().contains(strings[0].toLowerCase()));
               }
            }
         }
      }

      GGBoyClient.chatManager.sendWarning("Could not find the command specified.");
   }

   @EventHandler
   public void onChatMessageSend(ChatMessageSendEvent event) {
      String message = event.getMessage();
      if (message.startsWith(this.prefix)) {
         boolean flag = true;
         event.setCancelled(flag);
         this.dispatch(event.getMessage());
      }
   }

   public Command findCommand(String s2) {
      Optional optional = this.commands
         .stream()
         .filter(arg -> Objects.equals(s2.toLowerCase().toUpperCase(), arg.getName().toUpperCase()) || arg.getAliases().contains(s2.toLowerCase()))
         .findFirst();
      Object obj = null;
      return (Command)optional.orElse(obj);
   }

   public CommandHandler() {
      GGBoyClient.EVENT_BUS.subscribe(this);

      {
         Iterator iterator;
         
            iterator = new Reflections("me.ggboy.commands.impl").getSubTypesOf(Command.class).iterator();
         

         while (true) {
            try {
               if (!iterator.hasNext()) {
                  break;
               }

               Class clazz = (Class)iterator.next();
               if (clazz.getAnnotation(CommandInfo.class) != null && clazz != ModuleCommand.class) {
                  this.commands.add((Command)clazz.getDeclaredConstructor().newInstance());
               }
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException noSuchMethodException) {
               GGBoyClient.LOGGER.error("Failed to register the client's modules!", (Throwable)noSuchMethodException);
               break;
            }
         }
      }

      GGBoyClient.moduleManager.getList().forEach(arg -> this.commands.add(new ModuleCommand(((Module) arg))));
   }

   @Generated
   public void setPrefix(String s2) {
      this.prefix = s2;
   }

   @Generated
   public ArrayList getCommands() {
      return this.commands;
   }
}
