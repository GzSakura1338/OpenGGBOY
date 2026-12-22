package me.ggboy.utils.player;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class AngleUtils implements MinecraftAccess {
   public static double getYawTo(Entity entity) {
      return mc.player.getYaw()
         + MathHelper.wrapDegrees(
            (float)Math.toDegrees(Math.atan2(entity.getZ() - mc.player.getZ(), entity.getX() - mc.player.getX())) - 90.0F - mc.player.getYaw()
         );
   }

   public static double getPitchBetween(Vec3d vec, Vec3d vec2, float f) {
      double d = vec.getX() - vec2.getX();
      double d2 = vec.getY() - vec2.getY();
      double d3 = vec.getZ() - vec2.getZ();
      double d4 = Math.sqrt(d * d + d3 * d3);
      return f + MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(d2, d4))) - f);
   }

   public static double getTargetY(Entity entity, PlayerPart playerPart) {
      double d;
      if (playerPart == PlayerPart.Head) {
         d = entity.getEyeY();
      } else if (playerPart == PlayerPart.Body) {
         d = entity.getY() + entity.getHeight() / 2.0F;
      } else {
         d = entity.getY();
      }

      double d2 = entity.getX() - mc.player.getX();
      double d3 = d - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
      double d4 = entity.getZ() - mc.player.getZ();
      double d5 = Math.sqrt(d2 * d2 + d4 * d4);
      return mc.player.getPitch() + MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(d3, d5))) - mc.player.getPitch());
   }

   public static double getPitchTo(Vec3d vec) {
      double d = vec.getX() - mc.player.getX();
      double d2 = vec.getY() - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
      double d3 = vec.getZ() - mc.player.getZ();
      double d4 = Math.sqrt(d * d + d3 * d3);
      return mc.player.getPitch() + MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(d2, d4))) - mc.player.getPitch());
   }

   public static double getYawTo(BlockPos pos) {
      return mc.player.getYaw()
         + MathHelper.wrapDegrees(
            (float)Math.toDegrees(Math.atan2(pos.getZ() + 0.5 - mc.player.getZ(), pos.getX() + 0.5 - mc.player.getX()))
               - 90.0F
               - mc.player.getYaw()
         );
   }

   public static double getPitchTo(BlockPos pos) {
      double d = pos.getX() + 0.5 - mc.player.getX();
      double d2 = pos.getY() + 0.5 - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
      double d3 = pos.getZ() + 0.5 - mc.player.getZ();
      double d4 = Math.sqrt(d * d + d3 * d3);
      return mc.player.getPitch() + MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(d2, d4))) - mc.player.getPitch());
   }

   public static double getBodyCenterY(Entity entity) {
      return getTargetY(entity, PlayerPart.Body);
   }

   public static double getYawTo(Vec3d vec) {
      return mc.player.getYaw()
         + MathHelper.wrapDegrees(
            (float)Math.toDegrees(Math.atan2(vec.getZ() - mc.player.getZ(), vec.getX() - mc.player.getX())) - 90.0F - mc.player.getYaw()
         );
   }
}
