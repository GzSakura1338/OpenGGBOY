package me.ggboy.utils.world;

import java.util.UUID;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.Waypoints;
import me.ggboy.utils.player.GhostPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
public class PlayerWaypoint {
   public final String playerName;
   public final UUID uuid;
   public final Vec3d vec;
   public final String dimension;
   public final String serverAddress;
   public final GhostPlayerEntity ghostPlayerEntity;

   public PlayerWaypoint(Waypoints waypoints, PlayerEntity player) {
      this.playerName = player.getName().getString();
      this.uuid = player.getUuid();
      this.vec = player.getPos();
      this.dimension = WorldUtils.getDimensionName();
      this.serverAddress = GGBoyClient.serverTracker.getServerAddress();
      this.ghostPlayerEntity = new GhostPlayerEntity(player);
   }
}
