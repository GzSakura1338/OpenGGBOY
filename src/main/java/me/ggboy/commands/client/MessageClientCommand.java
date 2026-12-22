package me.ggboy.commands.client;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import me.ggboy.commands.ClientCommand;
import me.ggboy.commands.args.FriendArgument;
import me.ggboy.commands.args.PlayerNameArgument;
import me.ggboy.managers.ChatManager;
import me.ggboy.utils.player.PlayerUtils;
public class MessageClientCommand extends ClientCommand {
   @Override
   public void registerNodes(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder requiredArgumentBuilder = argument("name", PlayerNameArgument.getPlayerNameArgument());
      Command command = arg -> {
         String s = ((String)arg.getArgument("name", String.class)).replace("\"", "");
         String blockZ = "/msg " + s + " " + PlayerUtils.getDimensionKind().name() + "： " + mc.player.getBlockX() + " " + mc.player.getBlockZ();
         ChatManager.sendChatOrCommand(blockZ);
         return 1;
      };
      literalArgumentBuilder.then(requiredArgumentBuilder.executes(command));
      literalArgumentBuilder.then(literal("friend").then(argument("friendName", FriendArgument.getFriendArgument()).executes(arg -> {
         String s2 = (String)arg.getArgument("friendName", String.class);
         String s3 = "";
         String s4 = "\"";
         String s = s2.replace(s4, s3);
         String blockZ = "/msg " + s + " " + PlayerUtils.getDimensionKind().name() + "： " + mc.player.getBlockX() + " " + mc.player.getBlockZ();
         ChatManager.sendChatOrCommand(blockZ);
         return 1;
      })));
   }

   public MessageClientCommand() {
      super("posto", "私信给指定玩家当前坐标信息");
   }
}
