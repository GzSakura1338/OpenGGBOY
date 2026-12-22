package me.ggboy.utils.misc;

import java.util.ArrayDeque;
import java.util.Queue;
import me.ggboy.api.ObjectFactory;
public class ObjectPool {
   private final Queue queue = new ArrayDeque();
   private final ObjectFactory objectFactory;

   public ObjectPool(ObjectFactory objectFactory) {
      this.objectFactory = objectFactory;
   }

   public synchronized void release(Object obj) {
      this.queue.offer(obj);
   }

   public synchronized Object acquire() {
      return !this.queue.isEmpty() ? this.queue.poll() : this.objectFactory.createObject();
   }
}
