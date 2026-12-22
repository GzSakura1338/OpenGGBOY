package me.ggboy.utils.world;

import lombok.Generated;
import net.minecraft.util.math.Vec3d;
public class Waypoint {
   private final String name;
   private final Vec3d vec;
   private final String dimension;
   private final String serverAddress;

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public String getDimension() {
      return this.dimension;
   }

   @Generated
   public String getServerAddress() {
      return this.serverAddress;
   }

   @Generated
   public Vec3d getVec() {
      return this.vec;
   }

   public Waypoint(String s, Vec3d vec, String s2, String s3) {
      this.name = s;
      this.vec = vec;
      this.dimension = s2;
      this.serverAddress = s3;
   }
}
