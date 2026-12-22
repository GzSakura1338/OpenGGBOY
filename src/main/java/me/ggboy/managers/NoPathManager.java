package me.ggboy.managers;

import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
public class NoPathManager implements PathManager {
   @Override
   public void pathInDirection(float f) {
   }

   @Override
   public float getPitch() {
      return 0.0F;
   }

   @Override
   public void follow(Predicate predicate) {
   }

   @Override
   public boolean isPathing() {
      return false;
   }

   @Override
   public void mine(Block... value) {
   }

   @Override
   public String getName() {
      return "none";
   }

   @Override
   public void resumePathing() {
   }

   @Override
   public void pausePathing() {
   }

   @Override
   public void pathTo(BlockPos pos, boolean flag) {
   }

   @Override
   public void cancelPathing() {
   }

   @Override
   public float getYaw() {
      return 0.0F;
   }
}
