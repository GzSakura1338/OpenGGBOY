package me.ggboy.utils.math;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
public class MathUtils {
   public static double randomBetween(double d, double d2) {
      return Math.random() * (d - d2) + d2;
   }

   public static Vec3d scale(Vec3d vec, float f) {
      return vec.multiply(f);
   }

   public static Box toUnitBox(Vec3d vec) {
      return new Box(vec.x, vec.y, vec.z, vec.x + 1.0, vec.y + 1.0, vec.z + 1.0);
   }

   public static Vec3d toVec3d(BlockPos pos) {
      return new Vec3d(pos.getX(), pos.getY(), pos.getZ());
   }

   public static double round(double d, int i) {
      int i2 = (int)Math.pow(10.0, i);
      return (double)Math.round(d * i2) / i2;
   }

   public static double lerp(double d, double d2, double d3) {
      return d + (d2 - d) * d3;
   }

   public static float wrapAngle(float f) {
      f %= 360.0F;
      if (f < 0.0F) {
         f += 360.0F;
      }

      return f;
   }
}
