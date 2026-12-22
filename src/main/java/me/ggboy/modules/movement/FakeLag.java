package me.ggboy.modules.movement;

import java.util.ArrayList;
import java.util.Iterator;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.player.EntityInfoUtils;
import me.ggboy.utils.world.DistanceUnit;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Formatting;
public class FakeLag extends Module {
   public NumberSetting choke = new NumberSetting("Choke", "The delay to choke packets for.", 2, 1, 5);
   private final ArrayList<PlayerMoveC2SPacket> list = new ArrayList<>();
   private final MillisTimer millisTimer = new MillisTimer();
   private final MillisTimer flushTimer = new MillisTimer();
   private boolean flushing = false;

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.isOutOfWorld()) {
         if (event.getPacket() instanceof PlayerPositionLookS2CPacket
            || event.getPacket() instanceof DisconnectS2CPacket
            || event.getPacket() instanceof HealthUpdateS2CPacket arg && arg.getHealth() <= 0.0F) {
            this.flushBufferedPackets();
            this.flushTimer.reset();
         }
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (!this.isOutOfWorld() && !this.flushing && this.shouldBufferPackets() && event.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
         synchronized (this.list) {
            boolean flag = true;
            event.setCancelled(flag);
            this.list.add(playerMoveC2SPacket);
         }
      }
   }

   private boolean shouldBufferPackets() {
      return (EntityInfoUtils.getSpeed(mc.player, DistanceUnit.KILOMETERS) >= 5.0 || mc.player.fallDistance > 0.0F) && this.flushTimer.hasElapsed(1000);
   }

   @Override
   public void onEnable() {
      this.millisTimer.reset();
   }

   @Override
   public String getSuffix() {
      return (this.shouldBufferPackets() ? Formatting.GREEN : Formatting.RED) + "Choke";
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld() && !this.list.isEmpty()) {
         MillisTimer millisTimer = this.millisTimer;
         Integer integer = (int)(this.choke.getValue().floatValue() * 100.0F);
         if (millisTimer.hasElapsed(integer)) {
            this.flushBufferedPackets();
            this.millisTimer.reset();
         }
      }
   }

   @Override
   public void onDisable() {
      if (!this.isOutOfWorld()) {
         this.flushBufferedPackets();
      }
   }

   public FakeLag() {
      super("FakeLag", "Chokes sent packets to look like you are lagging.", ModuleCategory.MOVEMENT);
   }

   private void flushBufferedPackets() {
      synchronized (this.list) {
         boolean flag = true;
         this.flushing = flag;
         Iterator iterator = this.list.iterator();
         Iterator iterator2 = iterator;

         while (true) {
            boolean flag2 = iterator2.hasNext();
            if (!flag2) {
               this.list.clear();
               this.flushing = false;
               return;
            }

            PlayerMoveC2SPacket playerMoveC2SPacket = (PlayerMoveC2SPacket)iterator2.next();
            mc.player.networkHandler.sendPacket(playerMoveC2SPacket);
         }
      }
   }
}
