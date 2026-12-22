package me.ggboy.modules.combat;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ChatCommandSendEvent;
import me.ggboy.events.impl.ChatMessageSendEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KillEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.events.impl.TotemPopEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.misc.FakePlayer;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.misc.SoundFileUtils;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.player.PlayerEntity;
public class KillSay extends Module {
   private final String[] defaultKillMessages = new String[]{
      "Sit [username], GGBOY owns me and all!",
      "[username] I killed you with the power of GGBOY!",
      "Sorry [username], get good get GGBOY!",
      "I just killed [username] thanks to GGBOY!"
   };
   public BooleanSetting noFakePlayer = new BooleanSetting("NoFakePlayer", "不针对假人", true);
   public BooleanSetting kills = new BooleanSetting("Kills", "Sends a message when you kill someone.", true);
   public BooleanSetting pops = new BooleanSetting("Pops", "Sends a message when you pop someone.", false);
   public ModeSetting mode = new ModeSetting("Mode", "The mode for the messages.", "Default", new String[]{"Default", "Custom"});
   public StringSetting killFile = new StringSetting("KillFile", "The name of the file containing the kill messages.", "killfile.txt");
   public StringSetting popFile = new StringSetting("PopFile", "The name of the file containing the pop messages.", "popfile.txt");
   public NumberSetting delay = new NumberSetting("Delay", "The delay for the announcer.", 5, 0, 10);
   public BooleanSetting clientside = new BooleanSetting("Clientside", "Sends the messages only on your side.", false);
   public BooleanSetting greenText = new BooleanSetting("GreenText", "Makes your message green.", false);
   public BooleanSetting killStreak = new BooleanSetting("KillStreak", "Keeps track of your kills.", false);
   public BooleanSetting suicideIgnore = new BooleanSetting("SuicideIgnore", "Doesn't reset kill streak when you suicide.", false);
   private final ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();
   private List<String> list = new ArrayList<>();
   private List<String> customPopMessages = new ArrayList<>();
   private final MillisTimer millisTimer = new MillisTimer();
   private String lastMessage;
   private int killCount;
   private boolean suicideDeath = false;

   @EventHandler
   public void onChatMessageSend(ChatMessageSendEvent event) {
      if (!this.isOutOfWorld()) {
         this.millisTimer.reset();
      }
   }

   @EventHandler
   public void onTotemPop(TotemPopEvent event) {
      if (!this.isOutOfWorld() && event.getPlayer() != mc.player && GGBoyClient.targetTracker.isTracking(event.getPlayer()) && this.pops.getValue()) {
         if (this.noFakePlayer.getValue() && ((FakePlayer)GGBoyClient.moduleManager.getModule(FakePlayer.class)).isEnabled()) {
            PlayerEntity player = event.getPlayer();
            Class<FakePlayer> classValue = FakePlayer.class;
            if (player.equals(((FakePlayer)GGBoyClient.moduleManager.getModule(classValue)).getFakePlayer())) {
               return;
            }
         }

         synchronized (this.queue) {
            String s = this.formatKillMessage(event.getPlayer().getName().getString(), event.getCount());
            this.queue.add(s);
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld() && !this.queue.isEmpty()) {
         this.list = SoundFileUtils.readLines(new File("GGBOY/Client/" + this.killFile.getValue()));
         this.customPopMessages = SoundFileUtils.readLines(new File("GGBOY/Client/" + this.popFile.getValue()));
         synchronized (this.queue) {
            if (this.millisTimer.hasElapsed(this.delay.getValue().intValue() * 1000)) {
               String poll = (String)this.queue.poll();
               boolean flag = poll.isEmpty();
               if (!flag) {
                  flag = this.clientside.getValue();
                  if (flag) {
                     GGBoyClient.chatManager.sendMessage(poll);
                  } else {
                     ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
                     boolean flag2 = this.greenText.getValue();
                     ClientPlayNetworkHandler clientPlayNetworkHandler = networkHandler;
                     String s;
                     if (flag2) {
                        s = "> ";
                     } else {
                        s = "";
                     }

                     clientPlayNetworkHandler.sendChatMessage(s + poll);
                  }

                  this.lastMessage = poll;
               }

               this.millisTimer.reset();
            }
         }
      }
   }

   private String formatKillMessage(Object obj, int i) {
      String s;
      if (this.mode.getValue().equals("Custom") && !this.customPopMessages.isEmpty()) {
         do {
            s = ((String)this.customPopMessages.get((int)MathUtils.randomBetween(this.customPopMessages.size(), 0.0)))
               .replace("[myname]", mc.player.getName().getString())
               .replace("[username]", (String)obj)
               .replace("[pops]", i + "");
         } while (s.equals(this.lastMessage) && this.customPopMessages.size() > 1);
      } else {
         s = i + (i > 1 ? " pops " : " pop ") + (String)obj + "!";
      }

      return s;
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (event.getPlayer() == mc.player
         && (!this.suicideIgnore.getValue() || !this.suicideDeath && !((Suicide)GGBoyClient.moduleManager.getModule(Suicide.class)).isEnabled())) {
         this.killCount = 0;
      }

      this.suicideDeath = false;
   }

   @Override
   public String getSuffix() {
      return this.killCount + "";
   }

   private String formatDeathMessage(Object obj) {
      String s;
      if (this.mode.getValue().equals("Custom") && !this.list.isEmpty()) {
         do {
            String s2 = (String)this.list.get((int)MathUtils.randomBetween(this.list.size(), 0.0));
            String string = mc.player.getName().getString();
            String s3 = "[myname]";
            s = s2.replace(s3, string).replace("[username]", (String)obj);
         } while (s.equals(this.lastMessage) && this.list.size() > 1);
      } else {
         do {
            s = this.defaultKillMessages[(int)MathUtils.randomBetween(this.defaultKillMessages.length, 0.0)].replace("[username]", (String)obj);
         } while (Objects.equals(this.lastMessage, s));
      }

      return s;
   }

   @EventHandler
   public void onChatCommandSend(ChatCommandSendEvent event) {
      if (!this.isOutOfWorld()) {
         if (event.getMessage().contains("/kill")) {
            this.suicideDeath = true;
         }
      }
   }

   @EventHandler
   public void onKill(KillEvent event) {
      if (!this.isOutOfWorld() && event.getPlayer() != mc.player) {
         this.killCount++;
         synchronized (this.queue) {
            boolean flag = this.kills.getValue();
            if (flag) {
               this.queue.clear();
               String string = event.getPlayer().getName().getString();
               String s = this.formatDeathMessage(string);
               flag = this.queue.add(s);
            }
         }

         if (this.killStreak.getValue() && this.killCount > 1) {
            GGBoyClient.chatManager.sendMessage("You are on a " + this.killCount + " kill streak.");
         }
      }
   }

   public KillSay() {
      super("KillSay", "Automatically sends a message when you kill someone.", ModuleCategory.COMBAT);
      this.setDescription("垃圾话");
   }

   @Override
   public void onEnable() {
      this.queue.clear();
      this.millisTimer.reset();
      this.killCount = 0;
   }
}
