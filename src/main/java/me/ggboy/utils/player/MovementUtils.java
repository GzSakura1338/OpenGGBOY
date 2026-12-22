package me.ggboy.utils.player;

import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.impl.PlayerMoveEvent;
import me.ggboy.mixins.accessors.Vec3dAccessor;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector2d;
public class MovementUtils implements MinecraftAccess {
   public static double BASE_SPEED = 0.2873;

   public static double applyJumpBoost(double d) {
      if (mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
         d += (mc.player.getStatusEffect(StatusEffects.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
      }

      return d;
   }

   public static boolean isMoving() {
      return mc.player.sidewaysSpeed != 0.0F || mc.player.forwardSpeed != 0.0F;
   }

   public static double applySpeedEffects(double d) {
      if (mc.player.hasStatusEffect(StatusEffects.SPEED)) {
         d *= 1.0 + 0.2 * (mc.player.getStatusEffect(StatusEffects.SPEED).getAmplifier() + 1);
      }

      if (mc.player.hasStatusEffect(StatusEffects.SLOWNESS)) {
         d /= 1.0 + 0.2 * (mc.player.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier() + 1);
      }

      return d;
   }

   public static double[] directionSpeed(double d) {
      return new double[]{d * Math.cos(Math.toRadians(mc.player.getYaw() + 90.0F)), d * Math.sin(Math.toRadians(mc.player.getYaw() + 90.0F))};
   }

   public static void moveTowards(PlayerMoveEvent event, Vec3d vec, double d) {
      double d2 = Math.toRadians(RotationCalculator.rotationTo(vec)[0]);
      double d3 = -Math.sin(d2) * d;
      double d4 = Math.cos(d2) * d;
      double[] doubles = new double[]{vec.x - mc.player.getX(), vec.z - mc.player.getZ()};
      event.setMovement(new Vec3d(Math.abs(d3) < Math.abs(doubles[0]) ? d3 : doubles[0], event.getMovement().getY(), event.getMovement().getZ()));
      event.setMovement(new Vec3d(event.getMovement().getX(), event.getMovement().getY(), Math.abs(d4) < Math.abs(doubles[1]) ? d4 : doubles[1]));
      ((Vec3dAccessor)mc.player.getVelocity()).setX(0.0);
      ((Vec3dAccessor)mc.player.getVelocity()).setZ(0.0);
      event.setCancelled(true);
   }

   public static Vector2d getDirectionalInput(double d) {
      float f = mc.player.input.movementForward;
      float f2 = mc.player.input.movementSideways;
      float f3 = mc.player.getYaw();
      if (f == 0.0F && f2 == 0.0F) {
         return new Vector2d(0.0, 0.0);
      } else {
         if (f != 0.0F) {
            if (f2 >= 1.0F) {
               f3 += f > 0.0F ? -45 : 45;
               f2 = 0.0F;
            } else if (f2 <= -1.0F) {
               f3 += f > 0.0F ? 45 : -45;
               f2 = 0.0F;
            }

            if (f > 0.0F) {
               f = 1.0F;
            } else if (f < 0.0F) {
               f = -1.0F;
            }
         }

         double d2 = Math.cos(Math.toRadians(f3 + 90.0F));
         double d3 = Math.sin(Math.toRadians(f3 + 90.0F));
         return new Vector2d(f * d * d2 + f2 * d * d3, f * d * d3 - f2 * d * d2);
      }
   }
}
