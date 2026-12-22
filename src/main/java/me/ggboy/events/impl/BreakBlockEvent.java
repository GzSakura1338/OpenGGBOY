package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.util.math.BlockPos;
public class BreakBlockEvent extends Event {
   private final BlockPos pos;

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public BreakBlockEvent(BlockPos pos) {
      this.pos = pos;
   }
}
