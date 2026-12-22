package me.ggboy.modules.misc;

import java.util.concurrent.ConcurrentLinkedQueue;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ChatMessageSendEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PlayerAddEvent;
import me.ggboy.events.impl.PlayerRemoveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.math.MillisTimer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;
public class Welcomer extends Module {
   public BooleanSetting joins = new BooleanSetting("Joins", "Sends messages when a player joins the server", true);
   public BooleanSetting leaves = new BooleanSetting("Leaves", "Sends messages when a player leaves the server", true);
   public BooleanSetting clientside = new BooleanSetting("Clientside", "Sends the messages only on your side.", false);
   public BooleanSetting unicode = new BooleanSetting("Unicode", "Uses prettier unicode icons instead of normal arrows.", false);
   public BooleanSetting greenText = new BooleanSetting("GreenText", "Makes your message green.", false);
   public NumberSetting delay = new NumberSetting("Delay", "The delay for the announcer.", 5, 0, 30);
   private final String[] greetings = new String[]{"Hello, ", "Welcome to the server, ", "Good to see you, ", "Greetings, ", "Good evening, ", "Hey, "};
   private final String[] farewells = new String[]{
      "Goodbye, ", "See you later, ", "Bye bye, ", "I hope you had a good time, ", "Farewell, ", "See you next time, "
   };
   private final ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();
   private final MillisTimer millisTimer = new MillisTimer();

   @EventHandler
   public void onPlayerRemove(PlayerRemoveEvent event) {
      if (!this.isOutOfWorld()) {
         PlayerEntity player2 = mc.world.getPlayerByUuid(event.getUuid());
         if (player2 != null && this.leaves.getValue()) {
            if (this.clientside.getValue()) {
               GGBoyClient.chatManager
                  .sendMessage(
                     Formatting.DARK_GRAY
                        + "["
                        + Formatting.RED
                        + (this.unicode.getValue() ? "«" : "<")
                        + Formatting.DARK_GRAY
                        + "] "
                        + Formatting.GRAY
                        + player2.getName().getString()
                  );
            } else {
               this.queue.add(this.farewells[(int)MathUtils.randomBetween(this.farewells.length, 0.0)] + player2.getName().getString());
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         MillisTimer millisTimer = this.millisTimer;
         Integer integer = this.delay.getValue().intValue() * 1000;
         if (millisTimer.hasElapsed(integer) && !this.queue.isEmpty() && !this.clientside.getValue()) {
            String poll = (String)this.queue.poll();
            if (this.clientside.getValue()) {
               GGBoyClient.chatManager.sendMessage(poll);
            } else {
               mc.player.networkHandler.sendChatMessage((this.greenText.getValue() ? "> " : "") + poll);
            }

            this.millisTimer.reset();
         }
      }
   }

   @Override
   public void onEnable() {
      this.queue.clear();
      this.millisTimer.reset();
   }

   public Welcomer() {
      super("Welcomer", "Sends a message when a player joins or leaves the server.", ModuleCategory.MISCELLANEOUS);
   }

   @EventHandler
   public void onChatMessageSend(ChatMessageSendEvent event) {
      if (!this.isOutOfWorld()) {
         this.millisTimer.reset();
      }
   }

   @EventHandler
   public void onPlayerAdd(PlayerAddEvent event) {
      if (!this.isOutOfWorld()) {
         PlayerEntity player2 = mc.world.getPlayerByUuid(event.getUuid());
         if (player2 != null && this.joins.getValue()) {
            if (this.clientside.getValue()) {
               GGBoyClient.chatManager
                  .sendMessage(
                     Formatting.DARK_GRAY
                        + "["
                        + Formatting.GREEN
                        + (this.unicode.getValue() ? "»" : ">")
                        + Formatting.DARK_GRAY
                        + "] "
                        + Formatting.GRAY
                        + player2.getName().getString()
                  );
            } else {
               this.queue.add(this.greetings[(int)MathUtils.randomBetween(this.greetings.length, 0.0)] + player2.getName().getString());
            }
         }
      }
   }
}
