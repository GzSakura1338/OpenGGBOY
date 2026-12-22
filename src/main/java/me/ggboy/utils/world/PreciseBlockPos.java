package me.ggboy.utils.world;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
public class PreciseBlockPos extends BlockPos {
   public PreciseBlockPos(Vec3d vec, boolean flag) {
      this(vec.x, vec.y, vec.z, flag);
   }

   public PreciseBlockPos(double d, double d2, double d3) {
      super(MathHelper.floor(d), MathHelper.floor(d2), MathHelper.floor(d3));
   }

   public PreciseBlockPos(double d, double d2, double d3, boolean flag) {
      this(d, d2 + (flag ? 0.5 : 0.0), d3);
   }

   public PreciseBlockPos(Vec3d vec) {
      this(vec.x, vec.y, vec.z);
   }

}
