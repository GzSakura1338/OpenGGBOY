package me.ggboy.utils.world;

import lombok.Generated;
import me.ggboy.modules.combat.AutoPusher;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class PlaceMsg {
   public BlockPos pistonPos;
   public BlockPos redStonePos;
   public Direction direction;
   public boolean pistonFirst = false;
   public boolean placed = false;

   @Generated
   public void setRedStonePos(BlockPos pos) {
      this.redStonePos = pos;
   }

   public PlaceMsg(AutoPusher autoPusher, BlockPos pos, BlockPos pos2, Direction direction, boolean flag) {
      this.pistonPos = pos;
      this.redStonePos = pos2;
      this.direction = direction;
      this.pistonFirst = flag;
   }

   @Generated
   public int hashCode() {
      int i = 59 + (this.isPistonFirst() ? 79 : 97);
      i = i * 59 + (this.isPlaced() ? 79 : 97);
      BlockPos pistonPos = this.getPistonPos();
      i = i * 59 + (pistonPos == null ? 43 : pistonPos.hashCode());
      BlockPos redStonePos = this.getRedStonePos();
      i = i * 59 + (redStonePos == null ? 43 : redStonePos.hashCode());
      Direction direction = this.getDirection();
      return i * 59 + (direction == null ? 43 : direction.hashCode());
   }

   @Generated
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (!(obj instanceof PlaceMsg placeMsg)) {
         return false;
      } else if (!placeMsg.canEqual(this)) {
         return false;
      } else if (this.isPistonFirst() != placeMsg.isPistonFirst()) {
         return false;
      } else if (this.isPlaced() != placeMsg.isPlaced()) {
         return false;
      } else {
         BlockPos pistonPos = this.getPistonPos();
         BlockPos pistonPos2 = placeMsg.getPistonPos();
         if (pistonPos == null ? pistonPos2 == null : pistonPos.equals(pistonPos2)) {
            BlockPos redStonePos = this.getRedStonePos();
            BlockPos redStonePos2 = placeMsg.getRedStonePos();
            if (redStonePos == null ? redStonePos2 == null : redStonePos.equals(redStonePos2)) {
               Direction direction = this.getDirection();
               Direction direction2 = placeMsg.getDirection();
               return direction == null ? direction2 == null : direction.equals(direction2);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Generated
   public boolean isPlaced() {
      return this.placed;
   }

   @Generated
   public void setPistonPos(BlockPos pos) {
      this.pistonPos = pos;
   }

   @Generated
   public void setPistonFirst(boolean flag) {
      this.pistonFirst = flag;
   }

   @Generated
   public BlockPos getRedStonePos() {
      return this.redStonePos;
   }

   @Generated
   public void setPlaced(boolean flag) {
      this.placed = flag;
   }

   @Generated
   public void setDirection(Direction direction) {
      this.direction = direction;
   }

   @Generated
   protected boolean canEqual(Object obj) {
      return obj instanceof PlaceMsg;
   }

   @Generated
   public BlockPos getPistonPos() {
      return this.pistonPos;
   }

   @Generated
   public boolean isPistonFirst() {
      return this.pistonFirst;
   }

   @Generated
   public Direction getDirection() {
      return this.direction;
   }

   @Generated
   public String toString() {
      return "AutoPusher.PlaceMsg(pistonPos="
         + this.getPistonPos()
         + ", redStonePos="
         + this.getRedStonePos()
         + ", direction="
         + this.getDirection()
         + ", pistonFirst="
         + this.isPistonFirst()
         + ", placed="
         + this.isPlaced()
         + ")";
   }
}
