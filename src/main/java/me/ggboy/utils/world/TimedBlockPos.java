package me.ggboy.utils.world;

import lombok.Generated;
import net.minecraft.util.math.BlockPos;
public class TimedBlockPos {
   private BlockPos pos;
   private int age;
   private long timestamp;

   @Generated
   public TimedBlockPos(BlockPos pos, int i, long l) {
      this.pos = pos;
      this.age = i;
      this.timestamp = l;
   }

   @Generated
   public void setTimestamp(long l) {
      this.timestamp = l;
   }

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public int getAge() {
      return this.age;
   }

   @Generated
   public void setAge(int i) {
      this.age = i;
   }

   @Generated
   public long getTimestamp() {
      return this.timestamp;
   }

   @Generated
   public void setPos(BlockPos pos) {
      this.pos = pos;
   }
}
