package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.util.math.BlockPos;
public class BreakBlockGhostCheckEvent extends Event {
   private static final BreakBlockGhostCheckEvent breakBlockGhostCheckEvent = new BreakBlockGhostCheckEvent();
   public BlockPos pos;

   public static BreakBlockGhostCheckEvent create(BlockPos pos) {
      breakBlockGhostCheckEvent.setCancelled(false);
      breakBlockGhostCheckEvent.pos = pos;
      return breakBlockGhostCheckEvent;
   }
}
