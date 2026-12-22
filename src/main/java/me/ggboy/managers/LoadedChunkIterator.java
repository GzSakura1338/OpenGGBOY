package me.ggboy.managers;

import java.util.Iterator;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.mixins.accessors.ClientChunkManagerAccessor;
import me.ggboy.mixins.accessors.ClientChunkManagerClientChunkMapAccessor;
import net.minecraft.world.chunk.Chunk;
public class LoadedChunkIterator implements Iterator, MinecraftAccess {
   private final ClientChunkManagerClientChunkMapAccessor chunkMap = (ClientChunkManagerClientChunkMapAccessor)(Object)((ClientChunkManagerAccessor)mc.world.getChunkManager()).getChunks();
   private final boolean requireLoadedNeighbors;
   private int index = 0;
   private Chunk nextChunk;

   public boolean hasNext() {
      return this.nextChunk != null;
   }

   private boolean hasLoadedNeighbors(Object obj) {
      int i = ((Chunk)obj).getPos().x;
      int i2 = ((Chunk)obj).getPos().z;
      return mc.world.getChunkManager().isChunkLoaded(i + 1, i2)
         && mc.world.getChunkManager().isChunkLoaded(i - 1, i2)
         && mc.world.getChunkManager().isChunkLoaded(i, i2 + 1)
         && mc.world.getChunkManager().isChunkLoaded(i, i2 - 1);
   }

   private Chunk nextChunk() {
      Chunk nextChunk = this.nextChunk;
      this.nextChunk = null;

      while (this.index < this.chunkMap.getChunks().length()) {
         this.nextChunk = (Chunk)this.chunkMap.getChunks().get(this.index++);
         if (this.nextChunk != null && (!this.requireLoadedNeighbors || this.hasLoadedNeighbors(this.nextChunk))) {
            break;
         }
      }

      return nextChunk;
   }

   public Chunk getNext() {
      return this.nextChunk();
   }

   public Object next() {
      return this.getNext();
   }

   public LoadedChunkIterator(boolean flag) {
      this.requireLoadedNeighbors = flag;
      this.nextChunk();
   }
}
