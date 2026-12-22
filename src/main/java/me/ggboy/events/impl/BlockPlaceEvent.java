package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
public class BlockPlaceEvent extends Event {
   private static final BlockPlaceEvent blockPlaceEvent = new BlockPlaceEvent();
   public BlockPos pos;
   public Block block;

   public static BlockPlaceEvent create(BlockPos pos, Block block) {
      boolean flag = false;
      blockPlaceEvent.setCancelled(flag);
      blockPlaceEvent.pos = pos;
      blockPlaceEvent.block = block;
      return blockPlaceEvent;
   }
}
