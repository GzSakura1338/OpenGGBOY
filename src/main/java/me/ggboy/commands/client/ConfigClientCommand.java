package me.ggboy.commands.client;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.io.File;
import java.io.IOException;
import me.ggboy.GGBoyClient;
import me.ggboy.commands.ClientCommand;
import me.ggboy.commands.args.ConfigNameArgumentType;
import me.ggboy.render.color.ChatColors;
import me.ggboy.utils.misc.SoundFileUtils;
public class ConfigClientCommand extends ClientCommand {
   public ConfigClientCommand() {
      super("config", "config command");
   }

   @Override
   public void registerNodes(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(
         literal("load")
            .then(
               argument("config", ConfigNameArgumentType.getConfigNameArgumentType())
                  .executes(
                     arg -> {
                        Class<String> classValue = String.class;
                        String s = "config";
                        String s2 = (String)arg.getArgument(s, classValue);
                        if (!SoundFileUtils.fileExists("GGBOY/Configs/" + s2 + ".json")) {
                           GGBoyClient.chatManager.sendTaggedMessage("The specified configuration does not exist.", this.getTag(), this.getName());
                           return 1;
                        } else {
                           try {
                              GGBoyClient.configManager.loadConfig(s2);
                              GGBoyClient.chatManager
                                 .sendTaggedMessage(
                                    "Successfully loaded the " + ChatColors.getPrimaryColor() + s2 + ChatColors.getSecondaryColor() + " configuration.",
                                    this.getTag(),
                                    this.getName()
                                 );
                           } catch (IOException e) {
                              GGBoyClient.chatManager
                                 .sendTaggedMessage(
                                    "Failed to load the " + ChatColors.getPrimaryColor() + s2 + ChatColors.getSecondaryColor() + " configuration.",
                                    this.getTag(),
                                    this.getName()
                                 );
                           }

                           return 1;
                        }
                     }
                  )
            )
      );
      LiteralArgumentBuilder literalArgumentBuilder2 = literal("save");
      RequiredArgumentBuilder requiredArgumentBuilder = argument("config", StringArgumentType.word());
      Command command2 = arg -> {
         String s2 = (String)arg.getArgument("config", String.class);

         try {
            GGBoyClient.configManager.saveConfigStrict(s2);
            GGBoyClient.chatManager
               .sendTaggedMessage(
                  "Successfully saved the configuration to " + ChatColors.getPrimaryColor() + s2 + ".json" + ChatColors.getSecondaryColor() + ".",
                  this.getTag(),
                  this.getName()
               );
         } catch (IOException classValue) {
            GGBoyClient.chatManager
               .sendTaggedMessage(
                  "Failed to save the " + ChatColors.getPrimaryColor() + s2 + ChatColors.getSecondaryColor() + " configuration.", this.getTag(), this.getName()
               );
         }

         return 1;
      };
      literalArgumentBuilder.then(literalArgumentBuilder2.then(requiredArgumentBuilder.executes(command2)));
      literalArgumentBuilder2 = literal("noBindSave");
      ArgumentBuilder argumentBuilder = argument("config", StringArgumentType.word())
         .executes(
            arg -> {
               String s2 = (String)arg.getArgument("config", String.class);

               try {
                  GGBoyClient.configManager.saveConfigWithMeta(s2);
                  GGBoyClient.chatManager
                     .sendTaggedMessage(
                        "Successfully saved the configuration to " + ChatColors.getPrimaryColor() + s2 + ".json" + ChatColors.getSecondaryColor() + ".",
                        this.getTag(),
                        this.getName()
                     );
               } catch (IOException s) {
                  GGBoyClient.chatManager
                     .sendTaggedMessage(
                        "Failed to save the " + ChatColors.getPrimaryColor() + s2 + ChatColors.getSecondaryColor() + " configuration.",
                        this.getTag(),
                        this.getName()
                     );
               }

               return 1;
            }
         );
      literalArgumentBuilder.then(literalArgumentBuilder2.then(argumentBuilder));
      ArgumentBuilder argumentBuilder2 = literal("reload").executes(arg -> {
         GGBoyClient.configManager.loadAll();
         GGBoyClient.chatManager.sendTaggedMessage("Successfully reloaded the current configuration.", this.getTag(), this.getName());
         return 1;
      });
      literalArgumentBuilder.then(argumentBuilder2);
      literalArgumentBuilder.then(literal("show").executes(arg -> {
         GGBoyClient.chatManager.sendTaggedMessage("当前config:" + GGBoyClient.configManager.getConfigName(), this.getTag(), this.getName());
         return 1;
      }));
      literalArgumentBuilder.then(
         literal("del")
            .then(
               argument("config", ConfigNameArgumentType.getConfigNameArgumentType())
                  .executes(
                     arg -> {
                        Class<String> classValue = String.class;
                        String s2 = (String)arg.getArgument("config", classValue);
                        if (!SoundFileUtils.fileExists("GGBOY/Configs/" + s2 + ".json")) {
                           GGBoyClient.chatManager.sendError("Fail to delete the configuration.");
                           return 1;
                        } else {
                           File file = new File("GGBOY/Configs/" + s2 + ".json");
                           file.delete();
                           GGBoyClient.chatManager
                              .sendTaggedMessage(
                                 "Successfully to delete the configuration." + ChatColors.getPrimaryColor() + s2 + ChatColors.getSecondaryColor(),
                                 this.getTag(),
                                 this.getName()
                              );
                           return 1;
                        }
                     }
                  )
            )
      );
   }

   public String getTag() {
      return "Config";
   }
}
