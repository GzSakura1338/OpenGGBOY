package me.ggboy.managers;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.ClientMessageAccess;
import me.ggboy.api.ducks.ClientMessageLineAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.mixins.accessors.ChatHudAccessor;
import me.ggboy.modules.core.Commands;
import me.ggboy.modules.misc.BetterChat;
import me.ggboy.render.color.ChatColors;
import me.ggboy.utils.misc.TextStyleUtils;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.client.util.ChatMessages;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
public class ChatManager implements MinecraftAccess {
   private final List list = new ArrayList();

   public static void removeClientMessage(String s) {
      try {
         ArrayList list = new ArrayList();
         Iterator iterator = ((ChatHudAccessor)mc.inGameHud.getChatHud()).getMessages().iterator();

         while (iterator.hasNext()) {
            ChatHudLine chatHudLine = (ChatHudLine)iterator.next();
            if (((ClientMessageLineAccess)(Object)chatHudLine).sydney$isClientMessage()
               && !((ClientMessageLineAccess)(Object)chatHudLine).sydney$getClientIdentifier().isEmpty()
               && ((ClientMessageLineAccess)(Object)chatHudLine).sydney$getClientIdentifier().equals(s)) {
               list.add(chatHudLine);
            }
         }

         ArrayList list2 = new ArrayList();

         for (Visible visible : ((ChatHudAccessor)mc.inGameHud.getChatHud()).getVisibleMessages()) {
            if (((ClientMessageAccess)(Object)visible).sydney$isClientMessage()
               && !((ClientMessageAccess)(Object)visible).sydney$getClientIdentifier().isEmpty()
               && ((ClientMessageAccess)(Object)visible).sydney$getClientIdentifier().equals(s)) {
               list2.add(visible);
            }
         }

         ((ChatHudAccessor)mc.inGameHud.getChatHud()).getMessages().removeAll(list);
         ((ChatHudAccessor)mc.inGameHud.getChatHud()).getVisibleMessages().removeAll(list2);
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   public void queueInfo(String s, String s2) {
      List list = this.list;
      this.getClass();
      list.add(this.getPrefix(null) + Formatting.DARK_AQUA + " [" + Formatting.AQUA + s2 + Formatting.DARK_AQUA + "]: " + ChatColors.getSecondaryColor() + s);
   }

   public void sendTaggedMessage(String s, String s2, String s3) {
      if (mc.player != null && mc.inGameHud != null) {
         removeClientMessage(s3);
         this.getClass();
         Object obj = null;
         this.addMessage(
            this.getPrefix(obj) + Formatting.DARK_AQUA + " [" + Formatting.AQUA + s2 + Formatting.DARK_AQUA + "]: " + ChatColors.getSecondaryColor() + s, s3
         );
      }
   }

   public void sendHelp(String s) {
      if (mc.player != null && mc.inGameHud != null) {
         this.getClass();
         this.addMessage(
            this.getPrefix(null) + Formatting.DARK_BLUE + " [" + Formatting.BLUE + "?" + Formatting.DARK_BLUE + "] " + ChatColors.getSecondaryColor() + s
         );
      }
   }

   public void sendMessage(String s) {
      if (mc.player != null && mc.inGameHud != null) {
         this.getClass();
         this.addMessage(this.getPrefix(null) + " " + ChatColors.getSecondaryColor() + s);
      }
   }

   public ChatManager() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   public void queueWarning(String s) {
      List list = this.list;
      this.getClass();
      Object obj = null;
      list.add(this.getPrefix(obj) + Formatting.GOLD + " [" + Formatting.YELLOW + "!" + Formatting.GOLD + "] " + ChatColors.getSecondaryColor() + s);
   }

   public void queueHelp(String s) {
      List list = this.list;
      this.getClass();
      list.add(this.getPrefix(null) + Formatting.DARK_BLUE + " [" + Formatting.BLUE + "?" + Formatting.DARK_BLUE + "] " + ChatColors.getSecondaryColor() + s);
   }

   public void sendWarning(String s) {
      if (mc.player != null && mc.inGameHud != null) {
         this.getClass();
         this.addMessage(this.getPrefix(null) + Formatting.GOLD + " [" + Formatting.YELLOW + "!" + Formatting.GOLD + "] " + ChatColors.getSecondaryColor() + s);
      }
   }

   private String getPrefix(Object obj) {
      Class<Commands> classValue = Commands.class;
      if (!((Commands)GGBoyClient.moduleManager.getModule(classValue)).watermark2.getValue()) {
         return "";
      } else {
         String s = String.valueOf(TextStyleUtils.parseFormatting(((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).secondaryWatermarkColor.getValue()));
         String value = ((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).opening.getValue();
         String s2 = String.valueOf(TextStyleUtils.parseFormatting(((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).primaryWatermarkColor.getValue()));
         String s3 = (String)obj == null ? ((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).watermarkText.getValue() : (String)obj;
         String s4 = String.valueOf(TextStyleUtils.parseFormatting(((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).secondaryWatermarkColor.getValue()));
         Class<Commands> classValue2 = Commands.class;
         return s + value + s2 + s3 + s4 + ((Commands)GGBoyClient.moduleManager.getModule(classValue2)).closing.getValue();
      }
   }

   public void sendError(String s) {
      if (mc.player != null && mc.inGameHud != null) {
         this.getClass();
         this.addMessage(
            this.getPrefix(null) + Formatting.DARK_RED + " [" + Formatting.RED + "!!" + Formatting.DARK_RED + "] " + ChatColors.getSecondaryColor() + s
         );
      }
   }

   public static void sendChatOrCommand(String s) {
      mc.inGameHud.getChatHud().addToMessageHistory(s);
      if (s.startsWith("/")) {
         mc.player.networkHandler.sendChatCommand(s.substring(1));
      } else {
         mc.player.networkHandler.sendChatMessage(s);
      }
   }

   public void sendTaggedMessageWithId(String s, String s2, String s3) {
      if (mc.player != null && mc.inGameHud != null) {
         removeClientMessage(s3);
         this.getClass();
         this.addMessage(this.getPrefix(null) + " " + TextStyleUtils.parseFormatting("client") + s2 + " " + ChatColors.getSecondaryColor() + s, s3);
      }
   }

   private String getDefaultPrefix() {
      Object obj = null;
      return this.getPrefix(obj);
   }

   public void sendTaggedMessagePlain(String s, String s2) {
      if (mc.player != null && mc.inGameHud != null) {
         this.getClass();
         Object obj = null;
         String s3 = this.getPrefix(obj) + " " + TextStyleUtils.parseFormatting("client") + s2 + " " + ChatColors.getSecondaryColor() + s;
         this.addMessage(s3);
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.inGameHud != null) {
         if (!this.list.isEmpty()) {
            for (String s : (Iterable<String>) (new ArrayList(this.list))) {
               this.addMessage(s);
               this.list.remove(s);
            }
         }
      }
   }

   public void addTaggedMessage(String s, String s2) {
      if (mc.player != null && mc.inGameHud != null) {
         this.getClass();
         this.addMessage(
            this.getPrefix(null) + Formatting.DARK_AQUA + " [" + Formatting.AQUA + s2 + Formatting.DARK_AQUA + "]: " + ChatColors.getSecondaryColor() + s
         );
      }
   }

   public void addMessage(String s, String s2) {
      this.addClientMessage(Text.literal(s), s2);
   }

   public void queueMessage(String s) {
      List list = this.list;
      this.getClass();
      String s2 = this.getPrefix(null) + " " + ChatColors.getSecondaryColor() + s;
      list.add(s2);
   }

   public void addMessage(String s) {
      this.addClientMessage(Text.literal(s), "");
   }

   public void queueError(String s) {
      List list = this.list;
      this.getClass();
      list.add(this.getPrefix(null) + Formatting.DARK_RED + " [" + Formatting.RED + "!!" + Formatting.DARK_RED + "] " + ChatColors.getSecondaryColor() + s);
   }

   public void sendMessage(String s, String s2) {
      if (mc.player != null && mc.inGameHud != null) {
         removeClientMessage(s2);
         this.getClass();
         String s3 = this.getPrefix(null) + " " + ChatColors.getSecondaryColor() + s;
         this.addMessage(s3, s2);
      }
   }

   private void addClientMessage(Object obj, Object obj2) {
      ChatHudLine chatHudLine = new ChatHudLine(mc.inGameHud.getTicks(), (Text)obj, null, MessageIndicator.system());
      ((ClientMessageLineAccess)(Object)chatHudLine).sydney$setClientMessage(true);
      ((ClientMessageLineAccess)(Object)chatHudLine).sydney$setClientIdentifier((String)obj2);
      ((ChatHudAccessor)mc.inGameHud.getChatHud()).invokeLogChatMessage(chatHudLine);
      ((ChatHudAccessor)mc.inGameHud.getChatHud()).invokeAddMessage(chatHudLine);
      List list = ChatMessages.breakRenderedChatMessageLines(
         chatHudLine.content(), MathHelper.floor(mc.inGameHud.getChatHud().getWidth() / mc.inGameHud.getChatHud().getChatScale()), mc.textRenderer
      );

      for (int i = 0; i < list.size(); i++) {
         OrderedText orderedText = (OrderedText)list.get(i);
         if (mc.inGameHud.getChatHud().isChatFocused() && ((ChatHudAccessor)mc.inGameHud.getChatHud()).getScrolledLines() > 0) {
            ((ChatHudAccessor)mc.inGameHud.getChatHud()).setHasUnreadNewMessages(true);
            mc.inGameHud.getChatHud().scroll(1);
         }

         boolean flag = i == list.size() - 1;
         Visible visible = new Visible(chatHudLine.creationTick(), orderedText, chatHudLine.indicator(), flag);
         ((ClientMessageAccess)(Object)visible).sydney$setClientMessage(true);
         ((ClientMessageAccess)(Object)visible).sydney$setClientIdentifier((String)obj2);
         ((ChatHudAccessor)mc.inGameHud.getChatHud()).getVisibleMessages().addFirst(visible);
         if (((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).isEnabled()
            && ((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).animation.getValue()) {
            ((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).getMap().put(visible, System.currentTimeMillis());
         }
      }

      Class<BetterChat> classValue = BetterChat.class;
      if (!((BetterChat)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()
         || !((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).nolimit.getValue()) {
         while (((ChatHudAccessor)mc.inGameHud.getChatHud()).getVisibleMessages().size() > 100) {
            ((ChatHudAccessor)mc.inGameHud.getChatHud()).getVisibleMessages().removeLast();
         }
      }
   }
}
