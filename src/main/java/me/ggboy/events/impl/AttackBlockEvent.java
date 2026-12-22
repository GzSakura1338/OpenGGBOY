package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class AttackBlockEvent extends Event {
   private final BlockPos pos;
   private final Direction direction;

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public AttackBlockEvent(BlockPos pos, Direction direction) {
      this.pos = pos;
      this.direction = direction;
   }

   @Generated
   public Direction getDirection() {
      return this.direction;
   }
}
