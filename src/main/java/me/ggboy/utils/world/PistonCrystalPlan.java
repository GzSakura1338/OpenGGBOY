package me.ggboy.utils.world;

import me.ggboy.modules.combat.PistonCrystal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class PistonCrystalPlan {
   public BlockPos pos;
   public BlockPos pos2;
   public BlockPos pos3;
   public Direction direction;
   public boolean valid = false;

   public PistonCrystalPlan(PistonCrystal pistonCrystal) {
   }

   public BlockPos getRedstonePos() {
      return this.pos3;
   }

   public PistonCrystalPlan setAnchorPos(BlockPos pos) {
      this.pos = pos;
      return this;
   }

   public PistonCrystalPlan setFacing(Direction direction) {
      this.direction = direction;
      return this;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public PistonCrystalPlan setRedstonePos(BlockPos pos) {
      this.pos3 = pos;
      return this;
   }

   public boolean isValid() {
      return this.valid;
   }

   public BlockPos getPistonPos() {
      return this.pos2;
   }

   public Direction getDirection() {
      return this.direction;
   }

   public PistonCrystalPlan setValid(boolean flag) {
      this.valid = flag;
      return this;
   }

   public PistonCrystalPlan setPistonPos(BlockPos pos) {
      this.pos2 = pos;
      return this;
   }
}
