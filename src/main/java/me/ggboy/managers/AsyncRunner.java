package me.ggboy.managers;
public class AsyncRunner {
   public static void runAsync(Runnable task) {
      new TaskThread(task).start();
   }
}
