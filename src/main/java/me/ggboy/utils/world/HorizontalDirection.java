package me.ggboy.utils.world;

import net.minecraft.util.math.Direction;
public enum HorizontalDirection {
   NORTH(Direction.NORTH),
   EAST(Direction.EAST),
   SOUTH(Direction.SOUTH),
   WEST(Direction.WEST);

   private Direction direction;

   public Direction getDirection() {
      return this.direction;
   }

   private HorizontalDirection(Object obj) {
      this.direction = (Direction)obj;
   }
}
