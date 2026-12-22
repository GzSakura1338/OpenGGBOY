package me.ggboy.managers;

import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.UUID;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.GameJoinEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PlayerAddEvent;
import me.ggboy.events.impl.PlayerRemoveEvent;
import me.ggboy.events.impl.ServerConnectEvent;
import me.ggboy.modules.misc.FastLatency;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.math.Stopwatch;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Action;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Entry;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
public class ServerTracker implements MinecraftAccess {
   private final MillisTimer millisTimer = new MillisTimer();
   private final MillisTimer packetTimer = new MillisTimer();
   private final float[] tickRates = new float[20];
   private int tickRateIndex = 0;
   private long lastTimeUpdate = -1L;
   private long lastPacketTime;
   private long lastTimePacket;
   private long timePacketDelta;
   private float averageTps;
   private final ArrayDeque<Float> deque = new ArrayDeque<>(20);
   private Pair lastServerConnection;
   private Stopwatch stopwatch = new Stopwatch();

   @EventHandler
   public void onServerConnect(ServerConnectEvent event) {
      this.lastServerConnection = new ObjectObjectImmutablePair(event.getAddress(), event.getServerInfo());
   }

   public float getAverageTps() {
      return roundToTwoDecimals(this.averageTps);
   }

   public int getPing() {
      if (((FastLatency)GGBoyClient.moduleManager.getModule(FastLatency.class)).isEnabled()) {
         return ((FastLatency)GGBoyClient.moduleManager.getModule(FastLatency.class)).getLastLatency();
      } else {
         UUID uuid = mc.player.getUuid();
         PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(uuid);
         return playerListEntry == null ? 0 : playerListEntry.getLatency();
      }
   }

   @Generated
   public Pair getLastServerConnection() {
      return this.lastServerConnection;
   }

   @Generated
   public long getLastTimePacket() {
      return this.lastTimePacket;
   }

   public static float clamp(float f, float f2, float f3) {
      return f < f2 ? f2 : Math.min(f, f3);
   }

   public float getTps() {
      if (mc.player == null) {
         return 0.0F;
      } else if (System.currentTimeMillis() - this.lastPacketTime < 4000L) {
         return 20.0F;
      } else {
         int i = 0;
         float f = 0.0F;

         for (float f2 : this.tickRates) {
            if (f2 > 0.0F) {
               f += f2;
               i++;
            }
         }

         return f / i;
      }
   }

   @Generated
   public long getLastPacketTime() {
      return this.lastPacketTime;
   }

   public String getServerAddress() {
      if (mc.isInSingleplayer()) {
         return "Singleplayer";
      } else {
         return mc.getCurrentServerEntry() == null ? "unknow" : ServerAddress.parse(mc.getCurrentServerEntry().address).getAddress();
      }
   }

   public int getPingTicks() {
      return (int)(this.getPing() / 25.0F);
   }

   @Generated
   public MillisTimer getMillisTimer() {
      return this.millisTimer;
   }

   @Generated
   public float[] getTickRates() {
      return this.tickRates;
   }

   @Generated
   public ArrayDeque getDeque() {
      return this.deque;
   }

   @Generated
   public MillisTimer getPacketTimer() {
      return this.packetTimer;
   }

   @Generated
   public int getTickRateIndex() {
      return this.tickRateIndex;
   }

   @Generated
   public Stopwatch getStopwatch() {
      return this.stopwatch;
   }

   public ServerTracker() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   public String getServerBrand() {
      return mc.getCurrentServerEntry() != null && mc.getNetworkHandler() != null && mc.getNetworkHandler().getBrand() != null
         ? mc.getNetworkHandler().getBrand()
         : "Vanilla";
   }

   public static float roundToTwoDecimals(double d) {
      BigDecimal bigDecimal = new BigDecimal(d);
      bigDecimal = bigDecimal.setScale(2, RoundingMode.HALF_UP);
      return bigDecimal.floatValue();
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      this.packetTimer.reset();
      if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
         this.millisTimer.reset();
      }

      if (event.getPacket() instanceof WorldTimeUpdateS2CPacket) {
         this.tickRates[this.tickRateIndex] = Math.clamp(20.0F / ((float)(System.currentTimeMillis() - this.lastTimeUpdate) / 1000.0F), 0.0F, 20.0F);
         this.tickRateIndex = (this.tickRateIndex + 1) % this.tickRates.length;
         this.lastTimeUpdate = System.currentTimeMillis();
         if (this.lastTimePacket != 0L) {
            this.timePacketDelta = System.currentTimeMillis() - this.lastTimePacket;
            if (this.deque.size() > 20) {
               this.deque.poll();
            }

            this.deque.add(20.0F * (1000.0F / (float)this.timePacketDelta));
            float f = 0.0F;

            for (Float floatValue : this.deque) {
               f += clamp(floatValue, 0.0F, 20.0F);
            }

            this.averageTps = f / this.deque.size();
         }

         this.lastTimePacket = System.currentTimeMillis();
      }
   }

   public float getTpsFactor() {
      return this.getAverageTps() / 20.0F;
   }

   @Generated
   public long getTimePacketDelta() {
      return this.timePacketDelta;
   }

   @EventHandler
   public void onPlaySoundPacket(PacketReceiveEvent event) {
      if (mc.world != null) {
         if (event.getPacket() instanceof PlayerListS2CPacket playerListS2CPacket) {
            if (playerListS2CPacket.getActions().contains(Action.ADD_PLAYER)) {
               for (Entry entry : playerListS2CPacket.getPlayerAdditionEntries()) {
                  GGBoyClient.EVENT_BUS.post(new PlayerAddEvent(entry.profile().getId()));
               }
            }
         } else if (event.getPacket() instanceof PlayerRemoveS2CPacket playerRemoveS2CPacket) {
            for (UUID uUID : playerRemoveS2CPacket.profileIds()) {
               GGBoyClient.EVENT_BUS.post(new PlayerRemoveEvent(uUID));
            }
         }
      }
   }

   @EventHandler
   public void onGameJoin(GameJoinEvent event) {
      Arrays.fill(this.tickRates, 0.0F);
      this.tickRateIndex = 0;
      this.lastPacketTime = System.currentTimeMillis();
      this.lastTimeUpdate = System.currentTimeMillis();
   }

   @Generated
   public long getLastTimeUpdate() {
      return this.lastTimeUpdate;
   }
}
