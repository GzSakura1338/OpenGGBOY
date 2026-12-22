package me.ggboy.utils.math;

import java.util.concurrent.ConcurrentLinkedQueue;
public class RateCounter {
   private final ConcurrentLinkedQueue<Long> queue = new ConcurrentLinkedQueue<>();

   public void clear() {
      this.queue.clear();
   }

   public void record() {
      this.queue.add(System.currentTimeMillis() + 1000L);
   }

   public int getCount() {
      this.queue.removeIf(arg -> arg < System.currentTimeMillis());
      return this.queue.size();
   }
}
