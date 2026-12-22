package me.ggboy.commands.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.ggboy.GGBoyClient;
import me.ggboy.commands.ClientCommand;
import me.ggboy.commands.args.KitNameArgumentType;
public class KitClientCommand extends ClientCommand {
   public KitClientCommand() {
      super("kit", "设置kit信息");
   }

   @Override
   public void registerNodes(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(literal("save").then(argument("name", StringArgumentType.word()).executes(arg -> {
         String s = (String)arg.getArgument("name", String.class);
         GGBoyClient.kitManager.saveKit(s);
         return 1;
      })));
      literalArgumentBuilder.then(literal("delete").then(argument("name", KitNameArgumentType.getKitNameArgumentType()).executes(arg -> {
         Class<String> classValue = String.class;
         String s2 = "name";
         String s = (String)arg.getArgument(s2, classValue);
         GGBoyClient.kitManager.deleteKit(s);
         return 1;
      })));
      LiteralArgumentBuilder literalArgumentBuilder2 = literal("load");
      ArgumentBuilder argumentBuilder = argument("name", KitNameArgumentType.getKitNameArgumentType()).executes(arg -> {
         String s = (String)arg.getArgument("name", String.class);
         GGBoyClient.kitManager.loadKit(s);
         return 1;
      });
      literalArgumentBuilder.then(literalArgumentBuilder2.then(argumentBuilder));
      ArgumentBuilder argumentBuilder2 = literal("show").executes(arg -> {
         GGBoyClient.kitManager.loadActiveKit();
         return 1;
      });
      literalArgumentBuilder.then(argumentBuilder2);
   }
}
