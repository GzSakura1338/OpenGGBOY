package me.ggboy.utils.player;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class MovementPrediction implements MinecraftAccess {
   public static Box predictBoundingBox(PlayerEntity player, int i) {
      if (player == null) {
         return null;
      } else {
         double d = player.getX() - player.prevX;
         double d2 = player.getZ() - player.prevZ;
         double d3 = 0.0;
         double d4 = 0.0;

         for (double d5 = 1.0;
            d5 <= i && !mc.world.canCollide(player, player.getBoundingBox().offset(new Vec3d(d * d5, 0.0, d2 * d5)));
            d5 += 0.5
         ) {
            d3 = d * d5;
            d4 = d2 * d5;
         }

         Vec3d vec = new Vec3d(d3, 0.0, d4);
         return vec == null ? null : player.getBoundingBox().offset(vec);
      }
   }

   public static Box getBlockBoxAround(Entity entity, double d) {
      return new Box(
         MathHelper.floor(entity.getX() - d),
         MathHelper.floor(entity.getY() - d),
         MathHelper.floor(entity.getZ() - d),
         MathHelper.floor(entity.getX() + d),
         MathHelper.floor(entity.getY() + d),
         MathHelper.floor(entity.getZ() + d)
      );
   }

   public static BlockPos getFeetBlockPos(Entity entity) {
      return new BlockPos(
         entity.getBlockX(),
         MathHelper.floor(entity.getY() - Math.floor(entity.getY()) > 0.8 ? Math.floor(entity.getY()) + 1.0 : Math.floor(entity.getY())),
         entity.getBlockZ()
      );
   }
}
