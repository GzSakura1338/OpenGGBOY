package me.ggboy.mixins.accessors;

import java.util.List;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.client.gui.hud.ChatHudLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(ChatHud.class)
public interface ChatHudAccessor {
   @Accessor("messages")
   List<ChatHudLine> getMessages();

   @Accessor("visibleMessages")
   List<Visible> getVisibleMessages();

   @Accessor("scrolledLines")
   int getScrolledLines();

   @Accessor("hasUnreadNewMessages")
   void setHasUnreadNewMessages(boolean flag);

   @Invoker("logChatMessage")
   void invokeLogChatMessage(ChatHudLine chatHudLine);

   @Invoker("addVisibleMessage")
   void invokeAddVisibleMessage(ChatHudLine chatHudLine);

   @Invoker("addMessage")
   void invokeAddMessage(ChatHudLine chatHudLine);
}
