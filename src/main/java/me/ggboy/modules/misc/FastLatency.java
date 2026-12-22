package me.ggboy.modules.misc;

import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ChatColors;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.FastLatencyTimer;
import me.ggboy.utils.math.MillisTimer;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
public class FastLatency extends Module {
   public NumberSetting delay = new NumberSetting("Delay", "The amount of milliseconds that have to be waited for before resolving your ping again.", 100L, 0, 1000L);
   public BooleanSetting spikeNotifier = new BooleanSetting("SpikeNotifier", "Notifies you in chat whenever your ping spikes.", false);
   public NumberSetting threshold = new NumberSetting(
      "Threshold", "The amount of milliseconds that your ping has to increase for before notifying you.", new BooleanVisibility(this.spikeNotifier, true), 30, 0, 1000
   );
   private final MillisTimer millisTimer = new MillisTimer();
   private final FastLatencyTimer fastLatencyTimer = new FastLatencyTimer();
   private long pingRequestTime;
   private int lastLatency;

   public FastLatency() {
      super("FastLatency", "Makes ping resolving much faster.", ModuleCategory.MISCELLANEOUS);
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof CommandSuggestionsS2CPacket arg && arg.id() == 1000) {
         int i = (int)(System.currentTimeMillis() - this.pingRequestTime);
         if (this.spikeNotifier.getValue() && i - this.lastLatency > this.threshold.getValue().intValue()) {
            GGBoyClient.chatManager
               .sendMessage(
                  "Your ping has spiked to "
                     + ChatColors.getPrimaryColor()
                     + i
                     + "ms"
                     + ChatColors.getSecondaryColor()
                     + " from "
                     + ChatColors.getPrimaryColor()
                     + this.lastLatency
                     + "ms"
                     + ChatColors.getSecondaryColor()
                     + "!",
                  "module-" + this.getName().toLowerCase() + "-spike"
               );
         }

         this.lastLatency = i;
         this.fastLatencyTimer.clear();
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null) {
         if (this.fastLatencyTimer.hasPassed(1000L) && this.millisTimer.hasElapsed(this.delay.getValue().longValue())) {
            mc.getNetworkHandler().sendPacket(new RequestCommandCompletionsC2SPacket(1000, "/w "));
            this.pingRequestTime = System.currentTimeMillis();
            this.fastLatencyTimer.reset();
            this.millisTimer.reset();
         }
      }
   }

   @Generated
   public int getLastLatency() {
      return this.lastLatency;
   }

   @Override
   public String getSuffix() {
      return this.lastLatency + "ms";
   }
}
