package me.ggboy.utils.baritone;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.Goal;
import baritone.api.utils.SettingsUtil;
import me.ggboy.api.MinecraftAccess;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class CustomGoalXZ implements Goal {
   private static final double DIAGONAL_COST = 1.4142135623730951;
   private final float yaw;
   private int goalX;
   private int goalZ;
   private int recalcTicks;

   public CustomGoalXZ(float f) {
      this.yaw = f;
      this.recalculate();
   }

   public static double xzHeuristic(double d, double d2) {
      double d3 = Math.abs(d);
      double d4 = Math.abs(d2);
      double d5;
      double d6;
      if (d3 < d4) {
         d5 = d4 - d3;
         d6 = d3;
      } else {
         d5 = d3 - d4;
         d6 = d4;
      }

      d6 *= 1.4142135623730951;
      return (d6 + d5) * (Double)BaritoneAPI.getSettings().costHeuristic.value;
   }

   public double heuristic(int i, int i2, int i3) {
      int i4 = i - this.goalX;
      int i5 = i3 - this.goalZ;
      return xzHeuristic(i4, i5);
   }

   public int getGoalZ() {
      return this.goalZ;
   }

   public boolean isInGoal(int i, int i2, int i3) {
      return i == this.goalX && i3 == this.goalZ;
   }

   public void recalculate() {
      if (this.recalcTicks <= 0) {
         this.recalcTicks = 20;
         Vec3d pos = MinecraftAccess.mc.player.getPos();
         float f = (float)Math.toRadians(this.yaw);
         this.goalX = (int)Math.floor(pos.x - MathHelper.sin(f) * 100.0);
         this.goalZ = (int)Math.floor(pos.z + MathHelper.cos(f) * 100.0);
      }

      this.recalcTicks--;
   }

   public int getGoalX() {
      return this.goalX;
   }

   public String toString() {
      return String.format("GoalXZ{x=%s,z=%s}", SettingsUtil.maybeCensor(this.goalX), SettingsUtil.maybeCensor(this.goalZ));
   }
}
