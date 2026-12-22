package me.ggboy.utils.world;

import me.ggboy.managers.TargetTracker;
import net.minecraft.entity.player.PlayerEntity;
public class TrackedTarget {
   public final PlayerEntity player;
   private final long timestamp;

   public TrackedTarget(TargetTracker targetTracker, PlayerEntity player) {
      this.player = player;
      this.timestamp = System.currentTimeMillis();
   }
}
