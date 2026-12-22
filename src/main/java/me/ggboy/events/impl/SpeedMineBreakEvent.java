package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.util.math.BlockPos;
public class SpeedMineBreakEvent extends Event {
   private final BlockPos pos;

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public SpeedMineBreakEvent(BlockPos pos) {
      this.pos = pos;
   }
}
