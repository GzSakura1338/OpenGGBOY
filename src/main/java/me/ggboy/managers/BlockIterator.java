package me.ggboy.managers;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.utils.misc.ObjectPool;
import me.ggboy.utils.player.NameUtils;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos.Mutable;
public class BlockIterator implements MinecraftAccess {
   private static final ObjectPool objectPool = new ObjectPool(BlockIteratorTask::new);
   private static final List<BlockIteratorTask> blockIteratorTasks = new ArrayList<>();
   private static final List<Runnable> activeTasks = new ArrayList<>();
   private static final Mutable pos = new Mutable();
   private static int maxHorizontalRadius;
   private static int maxVerticalRadius;
   private static boolean disabled;

   public BlockIterator() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   public static void enqueuePostTask(Runnable task) {
      activeTasks.add(task);
   }

   public static void disable() {
      disabled = true;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (NameUtils.isWorldReady()) {
         int i = mc.player.getBlockX();
         int i2 = mc.player.getBlockY();
         int i3 = mc.player.getBlockZ();

         for (int i4 = i - maxHorizontalRadius; i4 <= i + maxHorizontalRadius; i4++) {
            for (int j = i3 - maxHorizontalRadius; j <= i3 + maxHorizontalRadius; j++) {
               for (int k = Math.max(mc.world.getBottomY(), i2 - maxVerticalRadius); k <= i2 + maxVerticalRadius && k <= 256; k++) {
                  pos.set(i4, k, j);
                  BlockState state = mc.world.getBlockState(pos);
                  int i5 = Math.abs(i4 - i);
                  int i6 = Math.abs(k - i2);
                  int i7 = Math.abs(j - i3);
                  Iterator iterator = blockIteratorTasks.iterator();

                  while (iterator.hasNext()) {
                     BlockIteratorTask blockIteratorTask = (BlockIteratorTask)iterator.next();
                     if (i5 <= blockIteratorTask.horizontalRadius && i6 <= blockIteratorTask.verticalRadius && i7 <= blockIteratorTask.horizontalRadius) {
                        disabled = false;
                        blockIteratorTask.action.accept(pos, state);
                        if (disabled) {
                           iterator.remove();
                        }
                     }
                  }
               }
            }
         }

         maxHorizontalRadius = 0;
         maxVerticalRadius = 0;

         for (BlockIteratorTask blockIteratorTask2 : blockIteratorTasks) {
            objectPool.release(blockIteratorTask2);
         }

         blockIteratorTasks.clear();

         for (Runnable task : activeTasks) {
            task.run();
         }

         activeTasks.clear();
      }
   }

   public static void register(int i, int i2, BiConsumer biConsumer) {
      maxHorizontalRadius = Math.max(maxHorizontalRadius, i);
      maxVerticalRadius = Math.max(maxVerticalRadius, i2);
      BlockIteratorTask acquire = (BlockIteratorTask)objectPool.acquire();
      acquire.action = biConsumer;
      acquire.horizontalRadius = i;
      acquire.verticalRadius = i2;
      blockIteratorTasks.add(acquire);
   }
}
