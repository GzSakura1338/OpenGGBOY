package me.ggboy.managers;

import java.util.ArrayList;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.utils.world.Waypoint;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.util.math.Vec3d;
public class WaypointManager implements MinecraftAccess {
   private final ArrayList<Waypoint> waypoints = new ArrayList<>();

   public void addWaypointWithContext(String s, Vec3d vec, String s2, String s3) {
      if (!this.hasWaypoint(s)) {
         this.waypoints.add(new Waypoint(s, vec, s2, s3));
      }
   }

   @Generated
   public ArrayList getWaypoints() {
      return this.waypoints;
   }

   public void clearWaypoints() {
      this.waypoints.clear();
   }

   public boolean hasWaypoint(String s) {
      return this.waypoints.stream().anyMatch(arg -> Objects.equals(s.toUpperCase(), arg.getName().toUpperCase()));
   }

   public void removeWaypoint(String s) {
      this.waypoints.removeIf(arg -> Objects.equals(s.toUpperCase(), arg.getName().toUpperCase()));
   }

   public void addWaypoint(String s, Vec3d vec) {
      this.addWaypointWithContext(s, vec, WorldUtils.getDimensionName(), GGBoyClient.serverTracker.getServerAddress());
   }
}
