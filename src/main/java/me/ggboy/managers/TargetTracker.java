package me.ggboy.managers;

import java.util.ArrayList;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.GameJoinEvent;
import me.ggboy.events.impl.KillEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.utils.world.TrackedTarget;
import net.minecraft.entity.player.PlayerEntity;
public class TargetTracker implements MinecraftAccess {
   private final ArrayList<TrackedTarget> trackedTargets = new ArrayList<>();

   private TrackedTarget getByPlayer(Object obj) {
      for (TrackedTarget trackedTarget : this.trackedTargets) {
         if (trackedTarget.player == (PlayerEntity)obj) {
            return trackedTarget;
         }
      }

      return null;
   }

   public boolean isTracking(PlayerEntity player) {
      for (TrackedTarget trackedTarget : this.trackedTargets) {
         if (trackedTarget.player == player) {
            return true;
         }
      }

      return false;
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (mc.player != null && mc.world != null) {
         PlayerEntity player = event.getPlayer();
         if (this.isTracking(player)) {
            synchronized (this.trackedTargets) {
               GGBoyClient.EVENT_BUS.post(new KillEvent(event.getPlayer()));
               ArrayList trackedTargets = this.trackedTargets;
               PlayerEntity player2 = event.getPlayer();
               trackedTargets.remove(this.getByPlayer(player2));
            }
         }
      }
   }

   @EventHandler
   public void onGameJoin(GameJoinEvent event) {
      this.trackedTargets.clear();
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player == null || mc.world == null) {
         ;
      }
   }

   public TargetTracker() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }
}
