package me.ggboy.api.ducks;

import net.minecraft.util.math.Vec3i;
import org.joml.Vector3d;
public interface MutableVec3d {
   default void set(Vec3i vec) {
      this.set(vec.getX(), vec.getY(), vec.getZ());
   }

   void setXZ(double d, double d2);

   default void set(Vector3d vector3d) {
      this.set(vector3d.x, vector3d.y, vector3d.z);
   }

   void set(double d, double d2, double d3);

   void setY(double d);
}
