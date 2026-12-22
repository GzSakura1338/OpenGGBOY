package me.ggboy.modules.player;

import java.util.concurrent.ConcurrentLinkedQueue;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.misc.FastLatency;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.network.DelayedKeepAlive;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
public class PingSpoof extends Module {
   public NumberSetting delay = new NumberSetting("Delay", "The delay of to send the packets at.", 200, 0, 5000);
   private final ConcurrentLinkedQueue<DelayedKeepAlive> delayedKeepAlives = new ConcurrentLinkedQueue<>();

   @Override
   public void onEnable() {
      if (((FastLatency)GGBoyClient.moduleManager.getModule(FastLatency.class)).isEnabled()) {
         this.setEnabled(false);
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.isOutOfWorld() && !((FastLatency)GGBoyClient.moduleManager.getModule(FastLatency.class)).isEnabled()) {
         if (event.getPacket() instanceof KeepAliveS2CPacket keepAliveS2CPacket) {
            event.setCancelled(true);
            ConcurrentLinkedQueue delayedKeepAlives = this.delayedKeepAlives;
            DelayedKeepAlive delayedKeepAlive = new DelayedKeepAlive(keepAliveS2CPacket, System.currentTimeMillis());
            delayedKeepAlives.add(delayedKeepAlive);
         }
      }
   }

   public PingSpoof() {
      super("PingSpoof", "假的ping值", ModuleCategory.PLAYER);
      this.setDescription("Ping欺骗");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         DelayedKeepAlive peek = (DelayedKeepAlive)this.delayedKeepAlives.peek();
         if (peek != null) {
            if (System.currentTimeMillis() - peek.time() >= this.delay.getValue().intValue()) {
               mc.getNetworkHandler().sendPacket(new KeepAliveC2SPacket(((DelayedKeepAlive)this.delayedKeepAlives.poll()).packet().getId()));
            }
         }
      }
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.delay.getValue().intValue());
   }
}
