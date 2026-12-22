package me.ggboy.commands.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import me.ggboy.GGBoyClient;
import me.ggboy.commands.ClientCommand;
import me.ggboy.managers.ChatManager;
public class DefaultsClientCommand extends ClientCommand {
   public String getTag() {
      return "Defaults";
   }

   public DefaultsClientCommand() {
      super("defaults", "重置参数");
   }

   @Override
   public void registerNodes(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(arg -> {
         try {
            GGBoyClient.configManager.resetDefaults();
            GGBoyClient.chatManager.sendTaggedMessage("已重置所有参数", this.getTag(), this.getName());
         } catch (IOException e) {
            ChatManager chatManager = GGBoyClient.chatManager;
            String message = "重置参数失败：" + e.getMessage();
            String name = this.getName();
            String tag = this.getTag();
            String s = message;
            chatManager.sendTaggedMessage(s, tag, name);
         }

         return 1;
      });
   }
}
