package me.ggboy.utils.world;

import lombok.Generated;
import net.minecraft.util.math.BlockPos;
public class Mine {
   public final BlockPos pos;
   public final float breakTime;
   public final long time;

   @Generated
   public Mine(BlockPos pos, float f, long l) {
      this.pos = pos;
      this.breakTime = f;
      this.time = l;
   }

   public String toString() {
      return "Mine{pos=" + this.pos + ", breakTime=" + this.breakTime + ", time=" + this.time + "}";
   }
}
