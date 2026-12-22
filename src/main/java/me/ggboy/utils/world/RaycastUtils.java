package me.ggboy.utils.world;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext;
public class RaycastUtils implements MinecraftAccess {
   public static Vec3d getBlockHitPoint(PlayerEntity player, BlockPos pos, double d) {
      VoxelShape voxelShape = mc.world.getBlockState(pos).getCollisionShape(mc.world, pos);
      Box box;
      if (mc.world.getBlockState(pos).getBlock().asItem() != Items.AIR && !voxelShape.isEmpty()) {
         box = voxelShape.getBoundingBox().offset(pos.getX(), pos.getY(), pos.getZ());
      } else {
         box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
      }

      Vec3d eyePos = player.getEyePos();
      Vec3d vec = player.getRotationVec(1.0F);
      Vec3d vec2 = eyePos.add(vec.multiply(d));
      return (Vec3d)box.raycast(eyePos, vec2).orElse(null);
   }

   public static boolean canSeeBlock(PlayerEntity player, BlockPos pos, double d) {
      Vec3d eyePos = player.getEyePos();
      Vec3d vec = player.getRotationVec(1.0F);
      Vec3d vec2 = eyePos.add(vec.multiply(d));
      Vec3d vec3 = getBlockHitPoint(player, pos, d);
      if (vec3 == null) {
         return false;
      } else {
         RaycastContext raycastContext = new RaycastContext(eyePos, vec3, ShapeType.COLLIDER, FluidHandling.NONE, player);
         BlockHitResult hitResult = mc.world.raycast(raycastContext);
         return hitResult.getType() == Type.MISS || hitResult.getBlockPos().equals(pos);
      }
   }

   public static boolean isLookingAtBlock(PlayerEntity player, BlockPos pos, double d) {
      Vec3d eyePos = player.getEyePos();
      Vec3d vec = player.getRotationVec(1.0F);
      Vec3d vec2 = eyePos.add(vec.multiply(d));
      RaycastContext raycastContext = new RaycastContext(eyePos, vec2, ShapeType.COLLIDER, FluidHandling.NONE, player);
      BlockHitResult hitResult = mc.world.raycast(raycastContext);
      return hitResult.getType() == Type.BLOCK ? hitResult.getBlockPos().equals(pos) : false;
   }
}
