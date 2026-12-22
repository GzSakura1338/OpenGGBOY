package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
public class EntityFallEvent extends Event {
   private static final EntityFallEvent entityFallEvent = new EntityFallEvent();
   public double heightDifference;
   public boolean onGround;
   public BlockState state;
   public BlockPos pos;

   public static EntityFallEvent create(double d, boolean flag, BlockState state, BlockPos pos) {
      entityFallEvent.heightDifference = d;
      entityFallEvent.onGround = flag;
      entityFallEvent.state = state;
      entityFallEvent.pos = pos;
      return entityFallEvent;
   }
}
