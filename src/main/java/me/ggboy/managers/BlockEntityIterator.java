package me.ggboy.managers;

import java.util.Iterator;
import java.util.Map;
import me.ggboy.mixins.accessors.ChunkAccessor;
import net.minecraft.block.entity.BlockEntity;
public class BlockEntityIterator implements Iterator {
   private final Iterator chunkIterator = new LoadedChunkIterator(false);
   private Iterator blockEntityIterator;

   public Object next() {
      return this.nextBlockEntity();
   }

   public BlockEntity nextBlockEntity() {
      return (BlockEntity)this.blockEntityIterator.next();
   }

   private void advanceChunk() {
      while (this.chunkIterator.hasNext()) {
         Map blockEntities = ((ChunkAccessor)this.chunkIterator.next()).getBlockEntities();
         if (!blockEntities.isEmpty()) {
            this.blockEntityIterator = blockEntities.values().iterator();
            break;
         }
      }
   }

   public boolean hasNext() {
      if (this.blockEntityIterator == null) {
         return false;
      } else if (this.blockEntityIterator.hasNext()) {
         return true;
      } else {
         this.advanceChunk();
         return this.blockEntityIterator.hasNext();
      }
   }

   public BlockEntityIterator() {
      this.advanceChunk();
   }
}
