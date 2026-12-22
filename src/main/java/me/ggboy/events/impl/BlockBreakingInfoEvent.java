package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.util.math.BlockPos;
public class BlockBreakingInfoEvent extends Event {
   private final int actorId;
   private final BlockPos pos;

   @Generated
   public int getActorId() {
      return this.actorId;
   }

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public BlockBreakingInfoEvent(int i, BlockPos pos) {
      this.actorId = i;
      this.pos = pos;
   }
}
