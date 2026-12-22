package me.ggboy.managers;

import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
public interface PathManager {
   float getPitch();

   void follow(Predicate predicate);

   void pausePathing();

   void cancelPathing();

   boolean isPathing();

   float getYaw();

   default void pathTo(BlockPos pos) {
      this.pathTo(pos, false);
   }

   void resumePathing();

   void mine(Block... value);

   String getName();

   void pathTo(BlockPos pos, boolean flag);

   void pathInDirection(float f);
}
