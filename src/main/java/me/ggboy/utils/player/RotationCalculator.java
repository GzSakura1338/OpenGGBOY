package me.ggboy.utils.player;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class RotationCalculator implements MinecraftAccess {
   public static float[] rotationTo(Vec3d vec) {
      double d = vec.z;
      double d2 = vec.y;
      double d3 = vec.x;
      return rotationFrom(mc.player, d3, d2, d);
   }

   public static float[] rotationTo(double d, double d2, double d3) {
      return rotationFrom(mc.player, d, d2, d3);
   }

   public static float[] rotationFrom(Entity entity, double d, double d2, double d3) {
      Vec3d vec = entity.getPos().add(0.0, entity.getEyeHeight(entity.getPose()), 0.0);
      double d4 = d - vec.x;
      double d5 = (d2 - vec.y) * -1.0;
      double d6 = d3 - vec.z;
      double d7 = MathHelper.sqrt((float)(d4 * d4 + d6 * d6));
      float f = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(d6, d4)) - 90.0);
      float f2 = (float)MathHelper.clamp(MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(d5, d7))), -90.0, 90.0);
      return new float[]{f + ((float)Math.random() - 0.5F) * 4.0F, f2 + ((float)Math.random() - 0.5F) * 4.0F};
   }

   public static float[] getEntityCenterRotation(Entity entity) {
      double d = entity.getX();
      double d2 = entity.getY() + entity.getEyeHeight(entity.getPose()) / 2.0;
      double d3 = entity.getZ();
      double d4 = d2;
      double d5 = d;
      return rotationFrom(mc.player, d5, d4, d3);
   }

   public static float[] getDirectionRotation(Direction direction) {
      return switch (direction) {
         case DOWN -> new float[]{mc.player.getYaw(), 90.0F};
         case UP -> new float[]{mc.player.getYaw(), -90.0F};
         case NORTH -> new float[]{180.0F, mc.player.getPitch()};
         case SOUTH -> new float[]{0.0F, mc.player.getPitch()};
         case WEST -> new float[]{90.0F, mc.player.getPitch()};
         case EAST -> new float[]{-90.0F, mc.player.getPitch()};
         default -> throw new MatchException(null, null);
      };
   }
}
